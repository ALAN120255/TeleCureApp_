/**
 * Cloud Functions for TeleCureApp — push notifications via FCM.
 *
 * Three triggers, matching the Firestore schema already used by the Android app
 * (see app/src/main/java/com/example/telecure/utils/Constants.kt):
 *
 *   1. onAppointmentCreated        appointments/{appointmentId}  (create) -> notify the doctor
 *   2. onAppointmentStatusChanged  appointments/{appointmentId}  (update) -> notify the patient
 *   3. onMessageCreated            messages/{messageId}          (create) -> notify the receiver
 *
 * Each trigger does two things:
 *   - Sends an FCM push to the recipient's stored fcmToken (so they get a system
 *     notification even if the app is closed).
 *   - Writes a matching document into the `notifications` collection, which is
 *     what NotificationsActivity / NotificationAdapter already read from.
 */

const { onDocumentCreated, onDocumentUpdated } = require("firebase-functions/v2/firestore");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore } = require("firebase-admin/firestore");
const { getMessaging } = require("firebase-admin/messaging");
const logger = require("firebase-functions/logger");

initializeApp();
const db = getFirestore();
const messaging = getMessaging();

/**
 * Sends a push notification to a single FCM token. Safe to call with a
 * missing/empty token (e.g. the recipient has never logged in on a device) —
 * it just logs and returns instead of throwing.
 */
async function sendPush(token, title, body, data = {}) {
  if (!token) {
    logger.info("Skipping push - recipient has no fcmToken on file");
    return;
  }
  try {
    await messaging.send({
      token,
      notification: { title, body },
      data: { ...data, title, body },
      android: { priority: "high", notification: { channelId: "telecure_channel" } },
    });
  } catch (err) {
    // A common, harmless cause here is a stale/uninstalled-app token.
    logger.warn("FCM send failed", { error: err.message, token });
  }
}

/** Look up a doctor's fcmToken by their doctor/uid id. */
async function getDoctorToken(doctorId) {
  const snap = await db.collection("doctors").doc(doctorId).get();
  return snap.exists ? snap.data().fcmToken : null;
}

/**
 * A recipient id might belong to a patient (`users` collection) or a doctor
 * (`doctors` collection) — the app stores them separately, so check both.
 */
async function getRecipientToken(userId) {
  const doctorSnap = await db.collection("doctors").doc(userId).get();
  if (doctorSnap.exists) return doctorSnap.data().fcmToken;
  const userSnap = await db.collection("users").doc(userId).get();
  return userSnap.exists ? userSnap.data().fcmToken : null;
}

/** Mirrors the in-app Notification model (models/Notification.kt). */
async function writeNotification(userId, title, message, type, referenceId) {
  await db.collection("notifications").add({
    userId,
    title,
    message,
    type,
    referenceId: referenceId || "",
    isRead: false,
    createdAt: Date.now(),
  });
}

// 1. New appointment booked -> notify the doctor.
exports.onAppointmentCreated = onDocumentCreated(
  "appointments/{appointmentId}",
  async (event) => {
    const appt = event.data?.data();
    const appointmentId = event.params.appointmentId;
    if (!appt?.doctorId) return;

    const title = "New Appointment Request";
    const body = `${appt.patientName || "A patient"} booked a ${
      appt.consultationType || "video"
    } consultation for ${appt.date || ""} at ${appt.timeSlot || ""}.`;

    const token = await getDoctorToken(appt.doctorId);
    await Promise.all([
      sendPush(token, title, body, { type: "appointment", appointmentId }),
      writeNotification(appt.doctorId, title, body, "appointment", appointmentId),
    ]);
  }
);

// 2. Appointment status changes (confirmed / cancelled / completed) -> notify the patient.
exports.onAppointmentStatusChanged = onDocumentUpdated(
  "appointments/{appointmentId}",
  async (event) => {
    const before = event.data?.before.data();
    const after = event.data?.after.data();
    const appointmentId = event.params.appointmentId;

    if (!after?.patientId || !before || before.status === after.status) return;

    const statusText =
      {
        confirmed: "confirmed",
        cancelled: "cancelled",
        completed: "marked as completed",
      }[after.status] || after.status;

    const title = "Appointment Update";
    const body = `Your appointment with Dr. ${
      after.doctorName || ""
    } on ${after.date || ""} was ${statusText}.`;

    const token = await getRecipientToken(after.patientId);
    await Promise.all([
      sendPush(token, title, body, { type: "appointment", appointmentId }),
      writeNotification(after.patientId, title, body, "appointment", appointmentId),
    ]);
  }
);

// 3. New chat message -> notify the receiver.
exports.onMessageCreated = onDocumentCreated(
  "messages/{messageId}",
  async (event) => {
    const msg = event.data?.data();
    const messageId = event.params.messageId;
    if (!msg?.receiverId) return;

    const title = msg.senderName ? `Message from ${msg.senderName}` : "New Message";
    const body = msg.messageType === "text" ? msg.content : "Sent an attachment";

    const token = await getRecipientToken(msg.receiverId);
    await Promise.all([
      sendPush(token, title, body, { type: "message", chatId: msg.chatId || "" }),
      writeNotification(msg.receiverId, title, body, "message", msg.chatId || messageId),
    ]);
  }
);

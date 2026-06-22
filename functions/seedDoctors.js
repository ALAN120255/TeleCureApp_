/**
 * One-time seed script — populates the "doctors" Firestore collection with
 * sample data, matching the exact field names/types the Android app expects
 * (see app/src/main/java/com/example/telecure/models/Doctor.kt).
 *
 * USAGE
 * -----
 * 1. Place this file inside your existing `functions/` folder (it already
 *    has firebase-admin installed there).
 * 2. Place `serviceAccountKey.json` in the SAME folder as this file.
 * 3. From the functions/ folder, run:
 *
 *      node seedDoctors.js
 *
 * 4. Check Firebase Console → Firestore → "doctors" collection to confirm
 *    the 5 documents were created.
 *
 * This script is SAFE TO RUN MULTIPLE TIMES — it uses `uid` as the document
 * ID (not auto-generated IDs), so re-running it just overwrites the same
 * five documents instead of creating duplicates.
 *
 * AUTH: this uses a service account key file (serviceAccountKey.json),
 * downloaded from Firebase Console → Project settings → Service accounts →
 * Generate new private key. Keep that file out of git (.gitignore it).
 */

const { initializeApp, cert } = require("firebase-admin/app");
const { getFirestore } = require("firebase-admin/firestore");
const serviceAccount = require("./serviceAccountKey.json");

initializeApp({
  credential: cert(serviceAccount),
  projectId: "telecure-app", // change this if you're seeding a different project
});

const db = getFirestore();
db.settings({ preferRest: true }); // avoids gRPC, which some networks/firewalls block

const doctors = [
  {
    uid: "doctor_001",
    name: "Sarah Johnson",
    email: "dr.sarah@telecure.com",
    phone: "+27821234567",
    specialty: "General Physician",
    qualification: "MBChB, MMed (Family Medicine)",
    experience: 8,
    rating: 4.8,
    reviewCount: 124,
    consultationFee: 350.0,
    about: "Dr. Sarah Johnson is a highly experienced general physician with 8 years of practice. She specialises in preventive care and chronic disease management.",
    hospital: "Netcare Christiaan Barnard Memorial Hospital",
    isAvailable: true,
    availableDays: ["Monday", "Tuesday", "Wednesday", "Thursday", "Friday"],
    languages: ["English", "Afrikaans"],
    profileImageUrl: "",
    fcmToken: "",
  },
  {
    uid: "doctor_002",
    name: "James Okonkwo",
    email: "dr.james@telecure.com",
    phone: "+27821234568",
    specialty: "Cardiologist",
    qualification: "MBChB, FCP(SA), Cert Cardiology",
    experience: 14,
    rating: 4.9,
    reviewCount: 208,
    consultationFee: 600.0,
    about: "Dr. Okonkwo is a leading cardiologist with expertise in interventional cardiology and heart failure management.",
    hospital: "Groote Schuur Hospital",
    isAvailable: true,
    availableDays: ["Monday", "Wednesday", "Friday"],
    languages: ["English"],
    profileImageUrl: "",
    fcmToken: "",
  },
  {
    uid: "doctor_003",
    name: "Priya Naidoo",
    email: "dr.priya@telecure.com",
    phone: "+27821234569",
    specialty: "Dermatologist",
    qualification: "MBChB, FCDerm(SA)",
    experience: 6,
    rating: 4.7,
    reviewCount: 89,
    consultationFee: 450.0,
    about: "Dr. Naidoo specialises in medical and cosmetic dermatology, treating conditions from acne and eczema to skin cancer screening.",
    hospital: "Milpark Hospital",
    isAvailable: true,
    availableDays: ["Tuesday", "Thursday", "Saturday"],
    languages: ["English", "Zulu", "Tamil"],
    profileImageUrl: "",
    fcmToken: "",
  },
  {
    uid: "doctor_004",
    name: "David van der Merwe",
    email: "dr.david@telecure.com",
    phone: "+27821234570",
    specialty: "Pediatrician",
    qualification: "MBChB, FCPaed(SA)",
    experience: 11,
    rating: 4.9,
    reviewCount: 312,
    consultationFee: 500.0,
    about: "Dr. Van der Merwe is a dedicated paediatrician committed to the health and wellbeing of children from birth through adolescence.",
    hospital: "Red Cross War Memorial Children's Hospital",
    isAvailable: true,
    availableDays: ["Monday", "Tuesday", "Thursday", "Friday"],
    languages: ["English", "Afrikaans"],
    profileImageUrl: "",
    fcmToken: "",
  },
  {
    uid: "doctor_005",
    name: "Fatima Hassan",
    email: "dr.fatima@telecure.com",
    phone: "+27821234571",
    specialty: "Psychiatrist",
    qualification: "MBChB, FCPsych(SA)",
    experience: 9,
    rating: 4.8,
    reviewCount: 156,
    consultationFee: 700.0,
    about: "Dr. Hassan is a compassionate psychiatrist focusing on anxiety, depression, PTSD, and mood disorders with a holistic, patient-centred approach.",
    hospital: "Weskoppies Psychiatric Hospital",
    isAvailable: true,
    availableDays: ["Monday", "Wednesday", "Thursday"],
    languages: ["English", "Afrikaans", "Arabic"],
    profileImageUrl: "",
    fcmToken: "",
  },
];

async function seed() {
  console.log(`Seeding ${doctors.length} doctors into project "telecure-app"...`);

  for (const doctor of doctors) {
    // Document ID = uid, so re-running this script overwrites instead of duplicating.
    await db.collection("doctors").doc(doctor.uid).set({
      ...doctor,
      createdAt: Date.now(),
    });
    console.log(`✔ Seeded: ${doctor.name} (${doctor.specialty})`);
  }

  console.log("\nDone! All 5 doctors are now in Firestore.");
  process.exit(0);
}

seed().catch((err) => {
  console.error("Seeding failed:", err);
  process.exit(1);
});

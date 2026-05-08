const express = require("express");
const cors = require("cors");
const admin = require("firebase-admin");

const app = express();
app.use(cors());
app.use(express.json());

// Firebase setup
const serviceAccount = require("./firebaseKey.json");

admin.initializeApp({
    credential: admin.credential.cert(serviceAccount)
});

const db = admin.firestore();
const patientsRef = db.collection("patients");

// GET patients
app.get("/patients", async (req, res) => {
    const snapshot = await patientsRef.get();
    const patients = snapshot.docs.map(doc => ({
        id: doc.id,
        ...doc.data()
    }));
    res.json(patients);
});

// ADD patient
app.post("/patients", async (req, res) => {
    try {
        const patient = req.body;

        if (!patient.patientID || !patient.patientName) {
            return res.status(400).json({ message: "Missing fields" });
        }

        const docRef = await patientsRef.add(patient);

        res.json({
            message: "Patient added successfully",
            id: docRef.id
        });

    } catch (error) {
        res.status(500).json({ error: error.message });
    }
});

const PORT = 3000;
app.listen(PORT, () => {
    console.log(`Server running on port ${PORT}`);
});
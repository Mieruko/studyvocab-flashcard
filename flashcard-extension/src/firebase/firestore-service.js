import { initializeApp, getApps } from "firebase/app";
import {
  getFirestore,
  collection,
  doc,
  setDoc,
  serverTimestamp
} from "firebase/firestore";

import { firebaseConfig } from "./firebase-config";

const app = getApps().length ? getApps()[0] : initializeApp(firebaseConfig);
const db = getFirestore(app);

export async function addWordToInbox(uid, payload) {
  const wordRef = doc(collection(db, "users", uid, "words"));

  const now = Date.now();

  const wordData = {
    id: wordRef.id,
    userId: uid,

    word: payload.word,
    meaning: payload.meaning || "",

    definitionEn: payload.definitionEn || "",
    phonetic: payload.phonetic || "",
    audioUrl: payload.audioUrl || "",
    example: payload.example || "",
    partOfSpeech: payload.partOfSpeech || "",
    tag: payload.tag || "extension",

    source: "extension",
    sourceUrl: payload.sourceUrl || "",
    sourceTitle: payload.sourceTitle || "",

    status: "inbox",
    reviewLevel: 0,
    nextReviewAt: null,

    syncStatus: "synced",

    createdAt: now,
    updatedAt: now,

    createdAtServer: serverTimestamp(),
    updatedAtServer: serverTimestamp()
  };

  await setDoc(wordRef, wordData);

  return wordData;
}
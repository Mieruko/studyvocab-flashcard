import {
  getFirebaseAuth,
  loginWithEmail,
  logoutUser,
  listenAuthState
} from "./firebase/auth-service";

import { addWordToInbox } from "./firebase/firestore-service";
import { getSelectedTextFromCurrentTab } from "./utils/selection-utils";
import { cleanSelectedWord, isValidWord } from "./utils/word-utils";

const authSection = document.getElementById("authSection");
const mainSection = document.getElementById("mainSection");

const emailInput = document.getElementById("emailInput");
const passwordInput = document.getElementById("passwordInput");
const loginBtn = document.getElementById("loginBtn");
const authMessage = document.getElementById("authMessage");

const userEmail = document.getElementById("userEmail");
const logoutBtn = document.getElementById("logoutBtn");

const wordInput = document.getElementById("wordInput");
const meaningInput = document.getElementById("meaningInput");
const tagInput = document.getElementById("tagInput");
const sourceTitle = document.getElementById("sourceTitle");
const sourceUrl = document.getElementById("sourceUrl");

const addWordBtn = document.getElementById("addWordBtn");
const mainMessage = document.getElementById("mainMessage");

let currentTabInfo = {
  title: "",
  url: ""
};

function setMessage(element, message, type = "") {
  element.textContent = message;
  element.className = `message ${type}`;
}

function setAuthLoading(loading) {
  loginBtn.disabled = loading;
  loginBtn.textContent = loading ? "Logging in..." : "Login";
}

function setAddLoading(loading) {
  addWordBtn.disabled = loading;
  addWordBtn.textContent = loading ? "Adding..." : "Add to StudyVocab";
}

async function initSelectedWord() {
  const result = await getSelectedTextFromCurrentTab();

  const cleanWord = cleanSelectedWord(result.selectedText);

  wordInput.value = cleanWord;
  currentTabInfo = {
    title: result.title,
    url: result.url
  };

  sourceTitle.textContent = result.title || "No title";
  sourceUrl.textContent = result.url || "No URL";
}

function showLoggedIn(user) {
  authSection.classList.add("hidden");
  mainSection.classList.remove("hidden");

  userEmail.textContent = user.email || user.uid;
}

function showLoggedOut() {
  authSection.classList.remove("hidden");
  mainSection.classList.add("hidden");

  userEmail.textContent = "-";
}

loginBtn.addEventListener("click", async () => {
  const email = emailInput.value.trim();
  const password = passwordInput.value.trim();

  if (!email || !password) {
    setMessage(authMessage, "Please enter email and password.", "error");
    return;
  }

  try {
    setAuthLoading(true);
    setMessage(authMessage, "");

    await loginWithEmail(email, password);

    setMessage(authMessage, "Login success.", "success");
  } catch (error) {
    setMessage(authMessage, error.message || "Login failed.", "error");
  } finally {
    setAuthLoading(false);
  }
});

logoutBtn.addEventListener("click", async () => {
  try {
    await logoutUser();
  } catch (error) {
    setMessage(mainMessage, error.message || "Logout failed.", "error");
  }
});

addWordBtn.addEventListener("click", async () => {
  const auth = getFirebaseAuth();
  const user = auth.currentUser;

  if (!user) {
    setMessage(mainMessage, "Please login first.", "error");
    return;
  }

  const rawWord = wordInput.value;
  const word = cleanSelectedWord(rawWord);

  if (!isValidWord(word)) {
    setMessage(mainMessage, "Invalid word or text too long.", "error");
    return;
  }

  const payload = {
    word,
    meaning: meaningInput.value.trim(),
    tag: tagInput.value.trim() || "extension",
    sourceTitle: currentTabInfo.title,
    sourceUrl: currentTabInfo.url
  };

  try {
    setAddLoading(true);
    setMessage(mainMessage, "");

    await addWordToInbox(user.uid, payload);

    setMessage(mainMessage, `Added "${word}" to Extension Inbox.`, "success");

    meaningInput.value = "";
  } catch (error) {
    setMessage(mainMessage, error.message || "Failed to add word.", "error");
  } finally {
    setAddLoading(false);
  }
});

listenAuthState((user) => {
  if (user) {
    showLoggedIn(user);
  } else {
    showLoggedOut();
  }
});

initSelectedWord();
chrome.runtime.onInstalled.addListener(() => {
  console.log("StudyVocab extension installed");
});

chrome.runtime.onMessage.addListener((message, sender, sendResponse) => {
  if (message?.type === "PING") {
    sendResponse({ ok: true });
    return true;
  }

  return false;
});
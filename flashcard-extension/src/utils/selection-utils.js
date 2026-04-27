export async function getCurrentTab() {
  const tabs = await chrome.tabs.query({
    active: true,
    currentWindow: true
  });

  return tabs[0] || null;
}

export async function getSelectedTextFromCurrentTab() {
  const tab = await getCurrentTab();

  if (!tab?.id) {
    return {
      selectedText: "",
      title: "",
      url: ""
    };
  }

  const response = await chrome.tabs.sendMessage(tab.id, {
    type: "GET_SELECTED_TEXT"
  }).catch(() => null);

  return {
    selectedText: response?.selectedText || "",
    title: tab.title || "",
    url: tab.url || ""
  };
}
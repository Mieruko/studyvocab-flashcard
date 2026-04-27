chrome.runtime.onMessage.addListener((e,r,t)=>{if(e?.type==="GET_SELECTED_TEXT"){const n=window.getSelection()?.toString()||"";return t({selectedText:n}),!0}return!1});

chrome.runtime.onInstalled.addListener(()=>{console.log("StudyVocab extension installed")});chrome.runtime.onMessage.addListener((e,r,n)=>e?.type==="PING"?(n({ok:!0}),!0):!1);

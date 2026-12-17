(()=>{'use strict';
let promptEvent=null;
const button=document.getElementById('installApp');
if(button){
  window.addEventListener('beforeinstallprompt',event=>{event.preventDefault();promptEvent=event;button.hidden=false});
  button.addEventListener('click',async()=>{if(!promptEvent)return;promptEvent.prompt();await promptEvent.userChoice;promptEvent=null;button.hidden=true});
  window.addEventListener('appinstalled',()=>{button.hidden=true});
}
if(location.hostname!=='appassets.androidplatform.net'&&'serviceWorker' in navigator){
  window.addEventListener('load',()=>navigator.serviceWorker.register('./sw.js',{scope:'./'}).catch(()=>{}));
}
})();
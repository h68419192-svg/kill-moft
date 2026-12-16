(()=>{'use strict';
const KEY='killmoft.registrations.v1';
const $=id=>document.getElementById(id);
const read=()=>{try{return JSON.parse(localStorage.getItem(KEY)||'[]')}catch{return []}};
const digits=s=>String(s).replace(/[۰-۹]/g,d=>'۰۱۲۳۴۵۶۷۸۹'.indexOf(d));
const toast=message=>{const el=$('toast');el.textContent=message;el.classList.add('show');setTimeout(()=>el.classList.remove('show'),2800)};
function render(){const rows=read();$('playerCount').textContent=digits(rows.length);const body=$('playersTable');if(!rows.length){body.innerHTML='<tr><td colspan="4" class="empty-state">هنوز بازیکنی در این مرورگر ثبت‌نام نکرده است.</td></tr>';return}body.innerHTML=rows.map((p,i)=>'<tr><td>'+digits(i+1)+'</td><td>'+escapeHtml(p.name)+'</td><td>'+escapeHtml(p.match)+'</td><td class="player-status">ثبت اولیه</td></tr>').join('')}
function escapeHtml(value){return String(value).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]))}
$('registerForm').addEventListener('submit',e=>{e.preventDefault();const name=$('playerName').value.trim();const uid=digits($('playerUid').value.trim());const match=$('matchName').value;const msg=$('formMessage');if(name.length<2){msg.textContent='نام بازیکن باید حداقل ۲ حرف باشد.';return}if(!/^[0-9]{5,24}$/.test(uid)){msg.textContent='UID باید فقط شامل ۵ تا ۲۴ رقم باشد.';return}const rows=read();if(rows.some(p=>p.uid===uid)){msg.textContent='این UID قبلاً در همین مرورگر ثبت شده است.';return}rows.push({name,uid,match,createdAt:new Date().toISOString()});try{localStorage.setItem(KEY,JSON.stringify(rows));msg.textContent='ثبت اولیه با موفقیت روی همین دستگاه ذخیره شد.';$('registerForm').reset();render();toast('ثبت اولیه انجام شد؛ هنوز برای مدیر ارسال نشده است.')}catch{msg.textContent='ذخیره‌سازی در مرورگر در دسترس نیست.'}});
document.querySelectorAll('.join-button').forEach(button=>button.addEventListener('click',()=>{$('matchName').value=button.dataset.match;$('register').scrollIntoView({behavior:'smooth'});setTimeout(()=>$('playerName').focus(),350)}));
$('menuButton').addEventListener('click',()=>$('mainNav').classList.toggle('open'));
document.querySelectorAll('#mainNav a').forEach(a=>a.addEventListener('click',()=>$('mainNav').classList.remove('open')));
render();
})();
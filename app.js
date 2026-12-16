(()=>{'use strict';
const $=id=>document.getElementById(id);
const digits=s=>String(s).replace(/[۰-۹]/g,d=>'۰۱۲۳۴۵۶۷۸۹'.indexOf(d));
const toast=message=>{const el=$('toast');el.textContent=message;el.classList.add('show');setTimeout(()=>el.classList.remove('show'),2800)};
const client=window.supabase?.createClient(
  'https://kmtzkgvlyncxfzmkjwxz.supabase.co',
  'sb_publishable_vdEpWcCMp6JKYfCIpz4vHg_h74NKkq-'
);
$('registerForm').addEventListener('submit',async e=>{
  e.preventDefault();
  const name=$('playerName').value.trim();
  const uid=digits($('playerUid').value.trim());
  const match=$('matchName').value;
  const msg=$('formMessage');
  const submit=$('registerForm').querySelector('button[type="submit"]');
  if(name.length<2||name.length>30){msg.textContent='نام بازیکن باید بین ۲ تا ۳۰ حرف باشد.';return}
  if(!/^[0-9]{5,32}$/.test(uid)){msg.textContent='UID باید فقط شامل ۵ تا ۳۲ رقم باشد.';return}
  if(!client){msg.textContent='اتصال به سامانه برقرار نشد؛ کمی بعد دوباره تلاش کن.';return}
  submit.disabled=true;submit.textContent='در حال ثبت‌نام…';msg.textContent='';
  try{
    const {data:tournament,error:lookupError}=await client.from('tournaments').select('id').eq('title',match).eq('status','open').limit(1).maybeSingle();
    if(lookupError)throw lookupError;
    if(!tournament){msg.textContent='این مسابقه فعلاً ثبت‌نام فعال ندارد.';return}
    const {error}=await client.from('registrations').insert({tournament_id:tournament.id,player_name:name,game_uid:uid});
    if(error){
      if(error.code==='23505'){msg.textContent='این UID قبلاً برای این مسابقه ثبت شده است.';return}
      throw error;
    }
    msg.textContent='ثبت‌نام با موفقیت در سامانه کیل هاوس انجام شد.';
    $('registerForm').reset();
    toast('ثبت‌نام آنلاین با موفقیت انجام شد!');
  }catch(err){
    console.error('KILL HOUSE registration error',err);
    msg.textContent='ثبت‌نام انجام نشد؛ اتصال اینترنت را بررسی و دوباره تلاش کن.';
  }finally{
    submit.disabled=false;submit.textContent='ثبت‌نام رایگان';
  }
});
document.querySelectorAll('.join-button').forEach(button=>button.addEventListener('click',()=>{
  $('matchName').value=button.dataset.match;
  $('register').scrollIntoView({behavior:'smooth'});
  setTimeout(()=>$('playerName').focus(),350);
}));
$('menuButton').addEventListener('click',()=>$('mainNav').classList.toggle('open'));
document.querySelectorAll('#mainNav a').forEach(a=>a.addEventListener('click',()=>$('mainNav').classList.remove('open')));
})();
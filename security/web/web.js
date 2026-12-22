// Web version helpers (the Android app injects the same things from MainActivity)
(function(){
  if(!/\/s\/[^\/]+\.html$/.test(location.pathname)) return;
  var b=document.createElement('a');b.id='__home';b.href='../index.html';b.textContent='⌂';
  b.style.cssText='position:fixed;bottom:18px;left:18px;width:52px;height:52px;border-radius:50%;background:#0f7c74;color:#fff;font-size:28px;line-height:52px;text-align:center;text-decoration:none;box-shadow:0 4px 14px #0004;z-index:99999;font-family:sans-serif';
  document.body.appendChild(b);
  // Remember the reading position of each lesson page
  var k='pos:'+location.pathname,t=0;
  function save(){try{localStorage.setItem(k,String(window.scrollY))}catch(e){}}
  var y=0;try{y=parseInt(localStorage.getItem(k))||0}catch(e){}
  if(y>0){var n=0,go=function(){window.scrollTo(0,y);if(++n<6)setTimeout(go,150)};go();}
  window.addEventListener('scroll',function(){clearTimeout(t);t=setTimeout(save,300)},{passive:true});
  window.addEventListener('pagehide',save);
  // Only one video plays at a time; if a video fails to load, try again (up to 3 times)
  document.querySelectorAll('video').forEach(function(v){
    v.addEventListener('play',function(){document.querySelectorAll('video').forEach(function(o){if(o!==v)o.pause()})});
    v.__tries=0;
    v.addEventListener('error',function(){
      if(v.__tries>=3)return; v.__tries++;
      var t=v.currentTime||0;
      setTimeout(function(){v.load();v.addEventListener('loadedmetadata',function f(){v.removeEventListener('loadedmetadata',f);try{v.currentTime=t}catch(e){}v.play().catch(function(){})})},1000*v.__tries);
    });
  });
  document.addEventListener('visibilitychange',function(){if(document.hidden){save();document.querySelectorAll('video').forEach(function(v){v.pause()})}});
})();

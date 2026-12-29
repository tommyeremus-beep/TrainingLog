const cacheName='tommy-traininglog-v1'
self.addEventListener('install',e=>e.waitUntil((async()=>{
 const cache=await caches.open(cacheName)
 await cache.addAll(['./','manifest.webmanifest','icon-192.png','icon-512.png'])
 await self.skipWaiting()
})()))
self.addEventListener('activate',e=>e.waitUntil(self.clients.claim()))
self.addEventListener('fetch',e=>{
 const req=e.request
 if(req.method!=='GET'||!req.url.startsWith(self.registration.scope))return
 e.respondWith((async()=>{
  const cache=await caches.open(cacheName)
  const key=req.mode==='navigate'?self.registration.scope:req
  try{
   const res=await fetch(req,req.mode==='navigate'?{cache:'no-cache'}:{})
   if(res.ok&&!res.redirected)await cache.put(key,res.clone()).catch(()=>{})
   return res
  }catch{return (await cache.match(key))||Response.error()}
 })())
})

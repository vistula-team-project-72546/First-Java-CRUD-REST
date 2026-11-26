const button = document.getElementById('run');
const results = document.getElementById('results');
const message = document.getElementById('message');
function node(tag,text){const element=document.createElement(tag);element.textContent=text;return element;}
async function request(method,path,body,expected){
 const response=await fetch(path,{method,headers:{'Content-Type':'application/json'},body:body?JSON.stringify(body):undefined});
 const text=await response.text();
 let parsed;try{parsed=text?JSON.parse(text):null;}catch{parsed=text;}
 const card=document.createElement('article');card.className='panel';
 card.append(node('h2',`${method} ${path}`),node('p',`HTTP ${response.status} · ${response.status===expected?'PASS':'FAIL'}`),node('pre',text?JSON.stringify(parsed,null,2):'(empty response body)'));
 results.append(card);
 if(response.status!==expected)throw new Error(`Expected HTTP ${expected}, received ${response.status}.`);
 return parsed;
}
button.addEventListener('click',async()=>{
 button.disabled=true;results.replaceChildren();message.textContent='Running requests…';let id;
 try{
  await request('GET','/api/info',null,200);
  const customer=await request('POST','/api/customers',{firstName:'VerificationJohn',lastName:'Example',email:'verification@example.com'},201);id=customer.id;
  await request('GET',`/api/customers/${id}`,null,200);
  await request('PUT',`/api/customers/${id}`,{firstName:'VerificationJane',lastName:'Example',email:'verification-jane@example.com'},200);
  await request('GET','/api/customers?name=VerificationJane',null,200);
  await request('GET','/api/customers/statistics',null,200);
  await request('DELETE',`/api/customers/${id}`,null,204);
  await request('GET',`/api/customers/${id}`,null,404);id=null;
  await request('POST','/api/customers',{firstName:'Invalid',lastName:'Email',email:'invalid'},400);
  message.textContent='All 9 HTTP checks passed. Temporary customer deleted.';message.className='notice';
 }catch(error){message.textContent=error.message;message.className='error';}
 finally{if(id)await fetch(`/api/customers/${id}`,{method:'DELETE'});button.disabled=false;}
});

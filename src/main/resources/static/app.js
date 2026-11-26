const byId = id => document.getElementById(id);
let editingId = null;
let busy = false;
async function api(path, options = {}) {
 const response = await fetch(path, {...options,headers:{'Content-Type':'application/json'}});
 const data = response.status === 204 ? null : await response.json();
 if (!response.ok) throw new Error(data.message || `Request failed (${response.status})`);
 return data;
}
function message(text, error = false) { byId('message').textContent = text; byId('message').className = error ? 'error' : 'notice'; }
function reset() { editingId = null; byId('customer-form').reset(); byId('form-heading').textContent = 'New customer'; byId('cancel').hidden = true; }
function node(tag, text) { const element = document.createElement(tag); if (text !== undefined) element.textContent = text; return element; }
async function load() {
 const data = await api(`api/customers?${new URLSearchParams({name:byId('search').value})}`);
 byId('customers').replaceChildren(); byId('count').textContent = `${data.length} customers in this view`;
 for (const customer of data) {
  const row = node('tr'); const actions = node('td');
  const edit = node('button','Edit'); edit.type='button'; edit.className='secondary';
  edit.addEventListener('click',() => {
   editingId=customer.id; byId('first-name').value=customer.firstName; byId('last-name').value=customer.lastName; byId('email').value=customer.email; byId('form-heading').textContent='Edit customer'; byId('cancel').hidden=false; byId('first-name').focus();
  });
  const remove=node('button','Delete'); remove.type='button'; remove.className='danger';
  remove.addEventListener('click', () => { if(confirm(`Delete ${customer.firstName} ${customer.lastName}?`)) run(async()=>{await api(`api/customers/${customer.id}`,{method:'DELETE'}); if(editingId===customer.id) reset();},'Customer deleted.'); });
  actions.className='actions'; actions.append(edit,remove); row.append(node('td',`${customer.firstName} ${customer.lastName}`),node('td',customer.email),actions); byId('customers').append(row);
 }
}
async function run(action, success) {
 if(busy)return; busy=true; document.querySelectorAll('button').forEach(button=>button.disabled=true);
 try { await action(); await load(); message(success); } catch(error) { message(error.message,true); }
 finally {busy=false;document.querySelectorAll('button').forEach(button=>button.disabled=false);}
}
byId('customer-form').addEventListener('submit',event=>{
 event.preventDefault(); const input={firstName:byId('first-name').value.trim(),lastName:byId('last-name').value.trim(),email:byId('email').value.trim()};
 run(async()=>{await api(editingId ? `api/customers/${editingId}` : 'api/customers',{method:editingId?'PUT':'POST',body:JSON.stringify(input)});reset();},'Customer saved.');
});
byId('cancel').addEventListener('click',reset);
byId('search-form').addEventListener('submit',event=>{event.preventDefault();run(async()=>{},'Search results updated.');});
byId('refresh').addEventListener('click',()=>run(async()=>{},'Latest customers loaded.'));
run(async()=>{},'Connected to the customer database.');

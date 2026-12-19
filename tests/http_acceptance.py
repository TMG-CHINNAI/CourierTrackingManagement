import os,re,datetime,json,urllib.request,urllib.parse,urllib.error,http.cookiejar,types
class NoRedirect(urllib.request.HTTPRedirectHandler):
 def redirect_request(self,*args,**kwargs):return None
class Session:
 def __init__(self):self.cookies=http.cookiejar.CookieJar()
 def req(self,url,data=None,params=None,allow_redirects=True):
  if params:url+='?'+urllib.parse.urlencode(params)
  handlers=[urllib.request.HTTPCookieProcessor(self.cookies)]
  if not allow_redirects:handlers.append(NoRedirect())
  op=urllib.request.build_opener(*handlers)
  try:r=op.open(urllib.request.Request(url,data=None if data is None else urllib.parse.urlencode(data).encode()))
  except urllib.error.HTTPError as e:r=e
  return types.SimpleNamespace(status_code=r.code,text=r.read().decode())
 def get(self,url,**kw):return self.req(url,**kw)
 def post(self,url,data,**kw):return self.req(url,data=data,**kw)
requests=types.SimpleNamespace(Session=Session,get=lambda *a,**k:Session().get(*a,**k))
B=os.getenv('COURIER_TEST_URL','http://localhost:8080/CourierTrackingManagement')
checks=[]
def check(ok,label):
 assert ok,label
 checks.append(label)
def token(s,path='/shipments/dashboard'):
 r=s.get(B+path);m=re.search(r'name="csrf" value="([^"]+)"',r.text);assert m,(r.status_code,r.text[:200]);return m[1]
def post(s,path,data):return s.post(B+path,data=dict(data,csrf=token(s)),allow_redirects=False)
def login(email,pwd):
 s=requests.Session();t=token(s,'/login.jsp');r=s.post(B+'/login',data={'email':email,'password':pwd,'csrf':t},allow_redirects=False);check(r.status_code==302,'Login '+email);return s
for i in [1,2]:
 s=requests.Session();t=token(s,'/register.jsp');r=s.post(B+'/register',data={'fullname':f'Customer {i}','email':f'customer{i}@example.com','contact':'9876543210','password':'Customer@123','csrf':t},allow_redirects=False);check(r.status_code==302,'Register '+str(i))
a=login('admin@portal.com','Admin@123');u=login('customer1@example.com','Customer@123');v=login('customer2@example.com','Customer@123')
for path in ['/shipments/dashboard','/shipments/list','/shipments/new','/shipments/users','/shipments/profile']:
 r=a.get(B+path);check(r.status_code==200,'Render '+path)
check(requests.get(B+'/shipments/list',allow_redirects=False).status_code==302,'Guest redirect')
check(a.post(B+'/shipments/create',data={}).status_code==403,'CSRF rejects missing token')
data=dict(customerId='2',senderName='Vamshi',senderPhone='9876543210',senderAddress='Hyderabad, Telangana',receiverName='Priya Sharma',receiverPhone='9876543211',receiverAddress='Bengaluru, Karnataka',weight='2.50',charge='180.00',expectedDate=str(datetime.date.today()+datetime.timedelta(days=4)),status='Booked',currentLocation='Hyderabad booking centre',note='Parcel received and booking confirmed')
r=post(a,'/shipments/create',data);check(r.status_code==302,'Create shipment')
r=a.get(B+'/shipments/list');m=re.search(r'detail\?id=(\d+)',r.text);assert m;id=m[1];track=re.search(r'CT-[A-F0-9]{32}',r.text).group(0)
check(track in u.get(B+'/shipments/list').text,'Owner can list shipment');check(track not in v.get(B+'/shipments/list').text,'Other customer cannot list shipment')
check(v.get(B+'/shipments/detail?id='+id).status_code==404,'Other customer cannot read shipment')
check(u.get(B+'/shipments/new').status_code==403,'User cannot open creation form');check(post(u,'/shipments/create',data).status_code==403,'User cannot create')
check(a.get(B+'/shipments/detail?id='+id).status_code==200,'Detail renders');check(a.get(B+'/shipments/edit?id='+id).status_code==200,'Edit renders')
check(track in a.get(B+'/shipments/list',params={'q':track}).text,'Tracking search');check(track not in a.get(B+'/shipments/list',params={'q':"' OR 1=1 --"}).text,'SQL injection treated as search text')
for k,val in [('weight','-1'),('weight','2.001'),('charge','-4'),('senderPhone','123'),('status','Unknown'),('expectedDate','bad'),('customerId','1')]:
 d=dict(data);d[k]=val;check(post(a,'/shipments/create',d).status_code==400,'Reject '+k+'='+val)
upd=dict(data,id=id,version='0',status='In transit',currentLocation='Bengaluru sorting hub',note='Arrived at destination hub')
check(post(a,'/shipments/update',upd).status_code==302,'Update status and location');check('Arrived at destination hub' in u.get(B+'/shipments/detail?id='+id).text,'Timeline shows new update')
check(post(a,'/shipments/update',upd).status_code==409,'Reject stale update')
upd.update(version='1',status='Booked');check(post(a,'/shipments/update',upd).status_code==400,'Reject backward status')
upd.update(status='Delivered',note='Handed to receiver');check(post(a,'/shipments/update',upd).status_code==302,'Mark delivered')
upd.update(version='2',status='In transit');check(post(a,'/shipments/update',upd).status_code==400,'Delivered status is final')
check(post(a,'/shipments/delete',dict(id=id,version='0')).status_code==409,'Reject stale delete')
check(post(a,'/shipments/delete',dict(id=id,version='2')).status_code==302,'Delete shipment')
check(a.get(B+'/shipments/detail?id='+id).status_code==404,'Deleted record unavailable')
check(a.get(B+'/shipments/detail?id=bad').status_code==400,'Reject invalid ID')
# Preserve illustrative records for UI screenshots.
for name,status in [('Priya Sharma','In transit'),('Rahul Verma','Booked'),('Ananya Rao','Delivered')]:
 d=dict(data,receiverName=name);post(a,'/shipments/create',d)
 if status!='Booked':
  html=a.get(B+'/shipments/list').text;sid=re.search(r'detail\?id=(\d+)',html).group(1)
  post(a,'/shipments/update',dict(d,id=sid,version='0',status=status,note='Shipment progress recorded',currentLocation='Bengaluru hub'))
d=dict(data,receiverName='<script>alert(1)</script>');post(a,'/shipments/create',d);html=a.get(B+'/shipments/list').text;check('&lt;script&gt;alert(1)&lt;/script&gt;' in html and '<script>alert(1)</script>' not in html,'Escape user text')
check(post(u,'/logout',{}).status_code==302,'Logout');check(u.get(B+'/shipments/list',allow_redirects=False).status_code==302,'Session invalidated')
print(json.dumps({'passed':len(checks),'checks':checks},indent=2));open('TEST_RESULTS.json','w').write(json.dumps({'passed':len(checks),'checks':checks},indent=2))

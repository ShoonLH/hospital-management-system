"""Use a fresh fictional database, a locally created portfolio-admin and two local servers."""
import argparse,http.cookiejar,urllib.request,urllib.error,urllib.parse

def client():
    return urllib.request.build_opener(urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()))

def call(c,path,fields=None,status=200):
    req=urllib.request.Request(BASE+path,data=urllib.parse.urlencode(fields).encode() if fields is not None else None)
    try:
        with c.open(req,timeout=10) as res:
            assert res.status==status,(path,res.status)
            return res.read().decode(errors="replace")
    except urllib.error.HTTPError as err:
        assert err.code==status,(path,err.code,status)
        return err.read().decode(errors="replace")

def login(c,username,password):
    return call(c,"/login",{"username":username,"password":password})

parser=argparse.ArgumentParser()
parser.add_argument("--base",required=True)
parser.add_argument("--admin-password",required=True)
args=parser.parse_args()
BASE=args.base.rstrip("/")
staff=client(); a=client(); b=client(); doctor=client()
assert "Dashboard" in login(staff,"portfolio-admin",args.admin_password)
assert "Invalid username or password" in login(client(),"portfolio-admin","wrong")
print("PASS first administrator sign-in and invalid password refusal")
for c,suffix in [(a,"a"),(b,"b")]:
    page=call(c,"/register",{"username":"patient-"+suffix,"password":"Sample-Patient-123","firstName":"Sample","lastName":"Patient "+suffix.upper(),"dateOfBirth":"2000-01-01","gender":"OTHER","phone":"0000000000","email":suffix+"@example.com","address":"Sample address"})
    assert "Patient Portal" in page and "Patient "+suffix.upper() in page,(suffix,page[:200])
assert "Patient B" not in call(a,"/patient/portal")
call(a,"/patients",{"action":"delete","patientId":"2"},403)
call(a,"/users",{"action":"create","username":"forbidden","password":"Example-Only-123","fullName":"Unauthorized","role":"ADMIN"},403)
print("PASS two fictional patient accounts, isolated portal and staff write refusals")
call(staff,"/doctors",{"action":"create","fullName":"Sample Doctor","username":"doctor-d","password":"Sample-Doctor-123","email":"doctor@example.com","phone":"0000000000","specialization":"General","licenseNumber":"SAMPLE-LICENSE","department":"General","consultationFee":"100.00"})
assert "Sample Doctor" in call(staff,"/doctors")
call(staff,"/doctors",{"action":"create","fullName":"Rejected Doctor","username":"rejected-doctor","password":"Sample-Doctor-123","email":"rejected@example.com","phone":"0000000000","specialization":"General","licenseNumber":"SAMPLE-LICENSE","department":"General","consultationFee":"100.00"})
assert "Invalid username or password" in login(client(),"rejected-doctor","Sample-Doctor-123")
print("PASS rejected duplicate doctor profile leaves no login account")
booking={"action":"book","doctorId":"1","appointmentDate":"2030-01-15","appointmentTime":"10:00","reason":"Fictional visit"}
assert "booked successfully" in call(a,"/patient/portal",booking)
assert "already booked" in call(b,"/patient/portal",booking)
call(b,"/patient/portal",{"action":"cancel","appointmentId":"1"})
call(staff,"/billing",{"action":"create","patientId":"2","amount":"100.00","tax":"5.00","appointmentId":""})
assert "105.00" in call(staff,"/billing")
assert "not authorized" in call(a,"/patient/portal",{"action":"pay","billId":"1","paymentMethod":"DEMO"})
print("PASS duplicate appointment refusal, bill total and ownership refusal")
assert "Doctor Portal" in login(doctor,"doctor-d","Sample-Doctor-123")
record={"action":"addRecord","patientId":"1","appointmentId":"1","visitDate":"2030-01-15","diagnosis":"Fictional demonstration record","symptoms":"Sample","prescription":"None","labResults":"None"}
call(doctor,"/doctor/portal",{**record,"patientId":"2"},403)
call(doctor,"/doctor/portal",record)
call(a,"/records",{"patientId":"2","doctorId":"1","visitDate":"2030-01-15","diagnosis":"Unauthorized"},403)
assert "Fictional demonstration record" in call(a,"/patient/portal?tab=records")
assert "Fictional demonstration record" not in call(b,"/patient/portal?tab=records")
call(staff,"/rooms",{"action":"create","roomNumber":"R101","roomType":"GENERAL","dailyRate":"25.00"})
assert "Room allocated" in call(staff,"/rooms",{"action":"allocate","roomId":"1","patientId":"1"})
assert "allocation failed" in call(staff,"/rooms",{"action":"allocate","roomId":"1","patientId":"2"})
assert "vacated successfully" in call(staff,"/rooms",{"action":"vacate","roomId":"1"})
print("PASS authorized synthetic medical record, patient separation and room allocation")
invalid=call(client(),"/register",{"username":"rollback-demo","password":"Sample-Patient-123","firstName":"Sample","lastName":"Rejected","dateOfBirth":"2000-01-01","gender":"OTHER","bloodGroup":"TOOLONG","phone":"0000000000","email":"invalid@example.com"})
assert "Failed to register patient account" in invalid
assert "Invalid username or password" in login(client(),"rollback-demo","Sample-Patient-123")
print("PASS failed patient registration does not leave a usable account")

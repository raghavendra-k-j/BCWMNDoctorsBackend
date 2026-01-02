+ 91 - 98686 29924 , support@mtalkz.com

Date : 27 / 01 / 2022 [http://www.mtalkz.com](http://www.mtalkz.com)

## Mtalkz

# SMS API

# Documentation


## SENDING SMS

## XML API

## CUSTOMIZE SMS

## PULL DLR RESPONSE

## PUSH DLR RESPONSE

## BALANCE API

## DELETE SCHEDULE API

## INTERNATIONAL SMS API

## WHATSAPP SMS API

## TEMPLATE API

## SENDER ID API

##### TABLE OF CONTENT

###### PAGE 3

###### PAGE 8

###### PAGE 10

###### PAGE 15

###### PAGE 19

###### PAGE 21

###### PAGE 23

###### PAGE 26

###### PAGE 30

###### PAGE 34

###### PAGE 36


```
Name Parameter Description Expected Values
```
```
API Key apikey
API/Working key generated
from your SMS Account
```
```
Alphanumeric working key
generated from web panel
```
```
Sender ID senderid
```
```
Sender ID assigned to your
account
```
```
Sender ID 6 Character only
allow
```
### 1. Sending SMS

#### HTTP API Specification

Add nearly any HTML within, even for linked list groups like the one below.

**Sending An SMS**

[http://msg.mtalkz.com/V](http://msg.mtalkz.com/V) 2 /http-api.php?

apikey=XXXXXXXXXXXXXXXX&senderid=XXXXXX&number=XXXXXXXXXXX,a

XXXXXXXXXXX,XXXXXXXXXXX&message=hello there&format=json

Sending An SMS Using Post method

[http://msg.mtalkz.com/V](http://msg.mtalkz.com/V) 2 /http-api-post.php

**Example Post Data**

If You are using post method to send message, then post only json

data. if you want to add other parameter then add similarly.

{

"APIKEY": "XXXXXXXXXXXXXXXX",

"SENDERID": "XXXXXX",

"NUMBER": "99XXXXXXXX,99XXXXXXXX",

"MESSAGE": "MESSAGE TO BE SEND",

"FORMAT": "JSON"

}

**HTTP API Specification**

The API parameter specifications are described in the following sections

**Mandatory Parameters**

The mandatory parameters in the HTTP API are tabulated below:


```
Mobile number number
```
```
Mobile number to which the SMS is
to be sent.The destination mobile
number can be with or without 91.
Also provide multiple numbers in
comma separated format.
```
```
Mobile number like 91 XXXXXXXXX OR
98908 XXXXX OR
91 XXXXXXXXX, 98908 XXXXX
```
```
Message message Message to be sent
```
```
Message text which is URL
encoded(Max 1000 char for normal,
500 for unicode).If message
contains short link then add
tx 5 .in/xyz/xxxxxxx in message content.
```
```
Name Parameter Description Expected Values
```
```
unicode unicode Tsoe^ nstp ies cinif yu^ tnhicaot^ dthee f^ omrmesasta.ge^ to^ be 2
```
```
Template ID tempid To^ specify^ that^ the^ message^ to^ be
sent with template data.
Example : 1 , 2 , 101
```
```
Schedule time time Date and time for scheduling an SMS
```
```
EX Format: YYYY-MM-DD
HH:MM:SS OR YYYY-MM-DD
HH:MM AM/PM
Like : 2016 - 12 - 06 04 : 45 pm
```
```
flash flash
To specify that the message is to be
sent in the flash format.^1
```
```
Short Link shortlink
```
```
To specify that the message to be
sent contain short link and message
body must be contain short link
"tx 5 .in/xyz/xxxxxxx".
```
```
1
```
```
Original URL originalurl
To specify that which url you want to
redirect on click.
```
```
The url you want to hit
Ex: http://www.example.com
```
```
Response Type format Ospuetpciufite^ fdo rbmy atht^ sish voaurlida^ bblee^ as Output^ formatt^ shhiso vualdri^ abbel^ eas^ specified^ by
```
```
Dlr URL dlrurl
```
```
If you required delivery report at your
end, set your dlr ulr at time of
message push
```
```
URL Like : http://www.XXXXXX.com or
http://XXXXXX.com
```
```
Principle Entity
Id
pe_id Smpeescsiafyg^ tehe^ principle^ entity^ id^ to^ send Ex: pe_id= 120346821103 XXXX
```
```
Template Id template_id Specify^ the^ template^ id^ to^ send
message
Ex: template_id= 290346821103 XXXX
```
**Optional Parameters**

The optional parameters in the HTTP API are tabulated below:


```
{
"status": "OK",
"data": [
{
"id": "32-1",
"mobile": "918800852106",
"status": "SUBMITTED"
},
{
"id": "32-2",
"mobile": "919004674356",
"status": "SUBMITTED"
},
{
"id": "32-3",
"mobile": "918471015383",
"status": "SUBMITTED"
}
],
"msgid" => "9813100982"
"message": "message Submitted successfully"
}
```
###### Example Responses

###### JSON

```
Array
(
[status] => OK
[data] => Array
(
[0] => Array
(
[id] => 34-
[mobile] => 918800852106
[status] => SUBMITTED
)
```
```
[1] => Array
(
[id] => 34-
[mobile] => 919004674356
[status] => SUBMITTED
)
```
```
[2] => Array
(
[id] => 34-
[mobile] => 918471015383
[status] => SUBMITTED
)
```
###### PHP


status It indicates the success or failure of your request.

message It indicates the success or failure message.

data All the response is wrapped in side data

mobile Mobile number the sms will be sent

status status of the message

msgid message id of the sent message

STATUS MESSAGE

AZQ 01 Kindly provide apikey

AZQ 02 Invalid Api Key

AZQ 03 Invalid user OR user is deactivated

AZQ 04 Invalid route

AZQ 05 Invalid senderid

AZQ 06 No message found

```
)
[msgid] => 9813100982
[message] => message Submitted successfully
)
```
```
{
"status":"AZQ02",
"message":"Invalid Api Key"
}
```
###### Error Response

##### Response Data

##### API Error Codes

```
The common error codes received while using the API to send an SMS is
in the below format :
```

AZQ 07 Schedule Datetime can't less than current time

AZQ 08 Invalid datetime format

AZQ 09 No numbers found

AZQ 10 You have insufficient credit

AZQ 12 Message campaign failed

AZQ 13 There is no numbers to send sms

AZQ 14 You have not provided shortlink value

AZQ 15 You have not provided Original Url

AZQ 16 You have not added tracking URL in messages content

AZQ 17 Invalid shortlink value


```
Name Parameter Description Expected Values
```
```
API Key apikey
API/Working key generated from your
SMS Account.
```
```
Alphanumeric working key
generated from web panel
```
```
SENDERId senderid Sender ID 6 Character only allow. Sender id EX: AZMARQ
```
```
NUMBER number
Enter multiple number SMS Node(can
repeat.(Required)
```
```
to : Mobile number in sms node.
(Required)
```
```
MESSAGE message
```
```
Message to be sent. In case of any
special characters in your message,
enclose it within CDATA a s in the
example.
```
### 2. XML API

**Send SMS using XML API :**

[http://msg.mtalkz.com/V](http://msg.mtalkz.com/V) 2 /xml-api.php?xml=&format=XML;

Below is the sample xml data before url encoding. You have to send below

xml in post method.

##### Sample XML Data :

##### Parameter Specifications :

```
<?xml version="1.0" encoding="UTF-8"?>
<api>
<apikey>XXXXXXXXXXXXXXX</apikey>
<senderid>XXXXX</senderid>
<time></time>
<unicode></unicode>
<message><![CDATA[Testing XML API by support ]]></message>
<sms>
<to>XXXXXXXX</to>
</sms>
<sms>
<to>XXXXXXXXX</to>
</sms>
</api>
```
Mandatory Parameters :


```
Name Parameter Description Expected Values
```
```
Date and Time datetime for schedule sms.
```
```
Unicode Unicode
```
```
2 (if you want to send
regional language msg then
use otherwise not required to
use this parameter).
```
```
Principle Entity Id pe_id
Specify the principle entity id
to send message
Ex: pe_id=120346821103XXXX
```
```
Template Id template_id
Specify the template id to
send message
```
```
Ex:
template_id=290346821103XX
XX
```
##### Optional Parameters

The optional parameters in the HTTP Balance API are tabulated below:

##### Error Response :

**Error Status**

**Success Status**

```
<?xml version=' 1. 0 ' encoding='UTF- 8 '?>
<api>
<status>Error</status>
<message>Please provide username and password.</message>
</api>
```
```
<?xml version=' 1. 0 ' encoding='UTF- 8 '?>
<api>
<status>OK</status>
<data>
<id> 2763392 - 1 </id>
<mobile> 918800852106 </mobile>
<status>SUBMITTED</status>
</data>
<data>
<id> 2763392 - 2 </id>
< 918744022180 </mobile>
<status>SUBMITTED</status>
</data>
<message>message Submitted successfully</message>
</api>
```

### 3. Customize SMS

**HTTP Customize API Specification**

Add nearly any HTML within, even for linked list groups like the one below.

**Sending Customize SMS**

[http://msg.mtalkz.com/V](http://msg.mtalkz.com/V) 2 /http-customize-api.php?

apikey=XXXXXXXXXXXXXXXX&senderid=XXXXXX&number=XXXXXXXXXXX,XXXXXX

XXXXX,XXXXXXXXXXX&message=msg 1 ^msg 2 ^msg 3 &shortlink= 1 &originalurl=XX

XXXXXX&format=json

**Sending An SMS Using Post method**

[http://msg.mtalkz.com/V](http://msg.mtalkz.com/V) 2 /http-customize-api-post.php

```
If You are using post method to send message, then post only json data. if you
want to add other parameter then add similarly.
```
##### Example Post Data

**HTTP Customize API Specification**

The API parameter specifications are described in the following sections

```
{
"apikey": "XXXXXXXXXXXXXXXX",
"senderid": "XXXXXX",
"format": "json",
"data": [
{
"number": " 91 XXXXXXXXXX",
"message": "This is test SMS 1 "
},
{
"number": " 91 XXXXXXXXXX",
"message": "This is test SMS 2 "
}
]
}
```

```
Name Parameter Description Expected Values
```
```
API Key apikey
```
```
API/Working key generated
from your SMS Account
```
```
Alphanumeric working key
generated from web panel
```
```
Sender ID senderid
Sender ID assigned to your
account
```
```
Sender ID 6 Character only
allow
```
```
Mobile
number
```
```
number
```
```
Mobile number to which the
SMS is to be sent.The
destination mobile number can
be with or without 91. Also
provide multiple numbers in
comma separated format.
```
```
Mobile number like
91XXXXXXXXX OR 98908XXXXX
OR 91XXXXXXXXX,98908XXXXX
```
```
Message message Message to be sent
```
```
Message text which is URL
encoded(Max 1000 char for
normal, 500 for unicode).If
message contains short link
then add tx5.in/xyz/xxxxxxx in
message content.
```
```
Name Parameter Description Expected Values
```
```
unicode unicode
To specify that the message to be
sent is in unicode format.
2
```
```
Template ID tempid
To specify that the message to be
sent with template data.
Example : 1, 2, 101
```
```
Schedule time time
Date and time for scheduling an
SMS
```
```
EX Format: YYYY-MM-DD
HH:MM:SS OR YYYY-MM-DD
HH:MM AM/PM
Like : 2016-12-06 04:45pm
```
```
flash flash
To specify that the message is to be
sent in the flash format.
1
```
**Mandatory Parameters**

The mandatory parameters in the HTTP Customize API are tabulated below

**Optional Parameters**

The optional parameters in the HTTP Customize API are tabulated below:


```
Name Parameter Description Expected Values
```
```
Short Link shortlink
To specify that the message to be
sent contain short link.
1
```
```
Original URL originalurl
To specify that which url you want
to redirect on click.
```
```
The url you want to hit
Ex: http://www.example.com
```
Response Type dlrurl

```
If you required delivery report at
your end, set your dlr ulr at time of
message push
```
```
URL Like : http://www.XXXXXX.com or
http://XXXXXX.com
```
```
Dlr URL pe_id
Specify the principle entity id to
send message
Ex: pe_id=120346821103XXXX
```
```
Template Id template_id
Specify the template id to send
message
```
```
Ex:
template_id=290346821103XXXX
```
##### Example Responses

##### JSON

```
{
"status": "OK",
"data": [
{
"id": " 32 - 1 ",
"mobile": " 918800852106 ",
"status": "SUBMITTED"
},
{
"id": " 32 - 2 ",
"mobile": " 919004674356 ",
"status": "SUBMITTED"
},
{
"id": " 32 - 3 ",
"mobile": " 918471015383 ",
"status": "SUBMITTED"
}
],
"msgid" => " 9813100982 "
"message": "message Submitted successfully"
}
```

##### PHP

##### Error Response

```
Array
(
[status] => OK
[data] => Array
(
[ 0 ] => Array
(
[id] => 34 - 1
[mobile] => 918800852106
[status] => SUBMITTED
)
```
```
[ 1 ] => Array
(
[id] => 34 - 2
[mobile] => 919004674356
[status] => SUBMITTED
)
```
```
[ 2 ] => Array
(
[id] => 34 - 3
[mobile] => 918471015383
[status] => SUBMITTED
)
)
[msgid] => 9813100982
[message] => message Submitted successfully
)
```
```
{
"status":"AZQ 02 ",
"message":"Invalid Api Key"
}
```

```
status It indicates the success or failure of your request.
```
```
message It indicates the success or failure message.
```
```
data All the response is wrapped in side data
```
```
mobile Mobile number the sms will be sent
```
```
status status of the message
```
```
msgid message id of the customize message
```
```
STATUS MESSAGE
```
```
AZQ 01 Kindly provide apikey
```
```
AZQ 02 Invalid Api Key
```
```
AZQ 03 Invalid user OR user is deactivated
```
```
AZQ 04 Invalid route
```
```
AZQ 05 Invalid senderid
```
```
AZQ 06 No message found
```
```
AZQ 07 Schedule Datetime can't less than current time
```
```
AZQ 08 Invalid datetime format
```
```
AZQ 09 No numbers found
```
```
AZQ 10 You have insufficient credit
```
###### Response Data

###### API Error Codes

The common error codes received while using the API to send an SMS is in the

below format :

```
AZQ 12 Message campaign failed
```
```
AZQ 13 There is no numbers to send sms
```
```
AZQ 14 You have not provided shortlink value
```
```
AZQ 15 You have not provided Original Url
```
```
AZQ 16 Invalid shortlink value
```

```
Name Parameter Description Expected Values
```
```
API Key apikey
API/Working key generated
from your SMS Account
```
```
Alphanumeric working key generated
from web panel
```
```
Id id
```
```
Response id{"id":"xxxxxxxx-x"}
to which you want to get
DLR Response.
```
```
id like {"id":"xxxxxxxx-x"} give the status of
a number like 98908 XXXXX
```
```
Name Parameter Description Expected Values
```
```
Response
Type
format
Output format should be as
specified by this variable.
```
```
PHP/JSON. Default response will be in
JSON
```
### 4. Pull DLR Response

**HTTP API Specification**

Add nearly any HTML within, even for linked list groups like the one below.

**Get DLR Response**

[http://msg.mtalkz.com/V](http://msg.mtalkz.com/V) 2 /http-dlr.php?apikey=XXXXXXXXXXXXXXXX&id=xxxxxxxx-

x,xxxxxxxx-x,xxxxxxxx-x&format=json

###### HTTP API Specification

The API parameter specifications are described in the following sections

**Mandatory Parameters**

**Optional Parameters**

The mandatory parameters in the HTTP API are tabulated below:

The optional parameters in the HTTP API are tabulated below:


**Example Responses**

##### JSON

```
{
"status": "OK",
"data": [
{
"id": " 32 - 1 ",
"mobile": " 8471015383 ",
"status": "submitted"
"status-desc": "delivered"
},
{
"id": " 32 - 2 ",
"mobile": " 8471015383 ",
"status": "submitted"
"status-desc": "delivered"
},
{
"id": " 32 - 3 ",
"mobile": " 8471015383 ",
"status": "submitted"
"status-desc": "delivered"
}
],
"message": "request Submitted successfully"
}
```
##### PHP

```
Array
(
[status] => OK
[data] => Array
(
[ 0 ] => Array
(
[id] => 34 - 1
[mobile] => 918800852106
[status] => submitted
[status-desc] => delivered
)
```
```
[ 1 ] => Array
(
[id] => 34 - 2
[mobile] => 919004674356
[status] => submitted
[status-desc] => delivered
)
```

```
status It indicates the success or failure of your request.
```
```
message It indicates the success or failure message.
```
```
data All the response is wrapped in side data
```
```
mobile Mobile number of which you get the response
```
```
status status of the response
```
```
status-desc status of the response by operator
```
```
[ 2 ] => Array
(
[id] => 34 - 3
[mobile] => 918471015383
[status] => submitted
[status-desc] => delivered
)
```
```
)
```
```
[message] => request Submitted successfully
)
```
```
{
"status":"AZQ 02 ",
"message":"Invalid Api Key"
}
```
**Error Response**

**Response Data**


```
STATUS MESSAGE
```
```
AZQ 01 Kindly provide apikey
```
```
AZQ 02 Invalid Api Key
```
```
AZQ 03 Invalid user OR user is deactivated
```
```
AZQ 04 Kindly provide response id
```
```
AZQ 05 At a time only 100 request can be sent
```
**API Error Codes**

The common error codes received while using the API to send an SMS is in the below format :

```
STATUS MESSAGE
```
```
Delivered Message has been delivered
```
```
Submitted Message has been submitted
```
```
Failed Message has failed
```
```
Other Some unknown issue
```
**API Response Codes**

The common error codes received while using the API to send an SMS is in the below format :


```
Name Parameter Description Expected Values
```
```
API Key apikey API/Worykoinugr SkMeyS^ gAecnceoruantetd^ from gAelpnhearanutemde frriocm^ w worekbin pga^ kneeyl
```
```
Sender ID senderid Sender ID assigned to your account Sender ID 6 Character only allow
```
```
Mobile number number
```
```
Mobile number to which the SMS is
to be sent.The destination mobile
number can be with or without 91.
Also provide multiple numbers in
comma separated format.
```
```
Mobile number like 91 XXXXXXXXX
OR 98908 XXXXX OR
91 XXXXXXXXX, 98908 XXXXX
```
```
Message message Message to be sent
```
```
Message text which is URL
encoded(Max 1000 char for
normal, 500 for unicode)
```
```
Dlr URL dlrurl
```
```
If you required delivery report at
your end, set your dlr ulr at time of
message push
```
```
URL Like : http://www.XXXXXX.com or
http://XXXXXX.com
```
```
Request Method reqmethod
```
```
reqmethod used for, in which
menthod you want response POST
or GET. If you not passing
reqmethod parameter value default
will be post menthod
```
```
"post" for POST and "get" for GET
```
### 5. PUSH DLR Response

**HTTP Push API Specification**

```
The DLR Push API sends the DLR to the Client's URL , the method used for pushing delivery
report onto the client's URL
```
**Get your SMS status through DLR push API**

```
http://msg.mtalkz.com/V 2 /http-api.php?
apikey=XXXXXXXXXXXXXXXX&senderid=XXXXXX&number=XXXXXXXXXXX,
XXXXXXXXXXX,XXXXXXXXXXX&message=hello there&format=json&dlrurl=your dlr
url&reqmethod=X
```
**HTTP API Specification**

The API parameter specifications are described in the following sections

**Mandatory Parameters**

The mandatory parameters in the HTTP API are tabulated below:


```
Your DLR URL your dlr ulr at time of message push
```
```
sender Sender-id.
```
```
msgid
The unique identification for message given at the time of
submission
```
```
mobile Mobile number of which you get the response
```
```
status
Status of the message.( 'Delivered','Submitted', 'DNDFailed',
'Failed', 'Other')
```
```
statusdesc
Final dlr response by operator like : Delivered to handset, Absent
Subscriber
```
```
delivereddate Delivered date
```
**Delivery Report Push Format using post method :**

**ULR response through post method :**

```
[ { "msgid": "xxxxxxxxxxxxxx", "errorCode": "xxxx", "dlrTime": "xxxxxxxxxx", "mobile": "xxxxxxxxxxx",
"status": "Delivered" }, { "msgid": "xxxxxxxxxxxxxx", "errorCode": "xxxx", "dlrTime": "xxxxxxxxxx",
"mobile": "xxxxxxxxxxx", "status": "Delivered" }, { "msgid": "xxxxxxxxxxxxxx", "errorCode": "xxxx",
"dlrTime": "xxxxxxxxxx", "mobile": "xxxxxxxxxxx", "status": "Delivered" } ]
```
**ULR response through GET method :**

```
Your dlr URL?
msgid=xxxxxxxxxxxxxx&errorCode=xxx&dlrTime=xxxxxxxxxx&mobile=xxxxxxxxxx&senderid
=xxxxxx&status=xxxxxxxxxx
```
**Response Dlr Push Paramerts Specification**


```
Name Parameter Description Expected Values
```
```
API Key apikey
API/Working key generated
from your SMS Account
```
```
Alphanumeric working key
generated from web panel
```
```
Name Parameter Description Expected Values
```
```
Response Type format
Output format should be as
specified by this variable.
```
```
PHP/JSON. Default response
will be in JSON
```
### 6. Balance API

**HTTP Balance API Specification**

Add nearly any HTML within, even for linked list groups like the one below.

**Get Your Balance Through API Key**

[http://msg.mtalkz.com/V](http://msg.mtalkz.com/V) 2 /http-balance-api.php?

apikey=XXXXXXXXXXXXXXXX&format=json

**HTTP Balance API Specification**

The API parameter specifications are described in the following sections

**Mandatory Parameters**

The mandatory parameters in the HTTP Balance API are tabulated below:

**Optional Parameters**

The optional parameters in the HTTP Balance API are tabulated below:


```
status It indicates the success or failure of your request.
```
```
message It indicates the success or failure message.
```
```
data All the response is wrapped in side data
```
###### JSON

###### PHP

###### Error Response

```
{
"status": "OK",
"data": [
{
"balance": " 50000 ",
"gateway": "Transactional"
},
],
"message": "Request Submitted Successfully"
}
```
```
Array
(
[status] => OK
[data] => Array
(
[balance] => 50000
[status] => Transactional
)
[message] => Request Submitted successfully
)
```
```
{
"status":"AZQ 02 ",
"message":"Invalid Api Key"
}
```
**Response Data**


```
Name Parameter Description Expected Values
```
```
API Key apikey
API/Working key generated
from your SMS Account
```
```
Alphanumeric working key
generated from web panel
```
```
Message
Id
msgid
Schedule Message id of
scheduled SMS
Message id EX: msgid= 100
```
```
Name Parameter Description Expected Values
```
```
Response
Type
format
Output format should be as
specified by this variable.
```
```
PHP/JSON. Default response will
be in JSON
```
### 7. Delete Schedule API

**HTTP Delete Schedule API Specification**

Add nearly any HTML within, even for linked list groups like the one below.

**Get Your Balance Through API Key**

[http://msg.mtalkz.com/V](http://msg.mtalkz.com/V) 2 /http-schedule-delete-api.php?

apikey=XXXXXXXXXXXXXXXX&msgid=XXXXX&format=json

**HTTP Delete Schedule API Specification**

The API parameter specifications are described in the following sections

**Mandatory Parameters**

The mandatory parameters in the HTTP Delete Schedule API are tabulated below:

**Optional Parameters**

The optional parameters in the HTTP Balance API are tabulated below:


```
status It indicates the success or failure of your request.
```
```
message It indicates the success or failure message.
```
```
data All the response is wrapped in side data
```
**Example Responses**

**JSON**

**PHP**

**Error Response**

```
{
"status": "OK",
"data": [
{
"id": " 100 ",
"Schedule Date": " 2018 - 08 - 10 04 : 45 pm"
},
],
"message": "Schedule message deleted successfully"
}
```
```
Array
(
[status] => OK
[data] => Array
(
[balance] => 100
[status] => 2018 - 08 - 10 04 : 45 pm
)
[message] => Schedule message deleted successfully
)
```
```
{
"status":"AZQ 02 ",
"message":"Invalid Api Key"
}
```
**Response Data**


```
STATUS MESSAGE
```
```
AZQ 01 Kindly provide apikey
```
```
AZQ 02 Invalid Api Key
```
```
AZQ 03 Kindly provide scheduled message id
```
```
AZQ 04 Invalid user OR user is deactivated
```
```
AZQ 05 Invalid route
```
```
AZQ 06 Sorry, We can not process this operations
```
```
AZQ 07 This message is not scheduled by API
```
```
AZQ 08 Invalid scheduled message id
```
**API Error Codes**

The common error codes received while using the API to send an SMS is in the below format :


```
Name Parameter Description Expected Values
```
```
API Key apikey
API/Working key generated
from your SMS Account
```
```
Alphanumeric working key
generated from web panel
```
```
Sender ID senderid
Sender ID assigned to your
account
Sender ID you have
```
```
Mobile number number
```
```
Mobile number to which the
SMS is to be sent.The
destination mobile number can
be with or without 91. Also
provide multiple numbers in
comma separated format.
```
```
Mobile number like 91 XXXXXXXXX
OR 98908 XXXXX OR
91 XXXXXXXXX, 98908 XXXXX
```
```
Message message Message to be sent
```
```
Message text which is URL
encoded(Max 1000 char for
normal, 500 for unicode).If
message contains short link then
add tx 5 .in/xyz/xxxxxxx in message
content.
```
### 8. International SMS API

**HTTP API Specification**

Add nearly any HTML within, even for linked list groups like the one below.

**Sending An SMS**

[http://msg.mtalkz.com/V](http://msg.mtalkz.com/V) 2 /http-api-int.php?

apikey=XXXXXXXXXXXXXXXX&senderid=XXXXXX&number=XXXXXXXXXXX,

XXXXXXXXXXX,XXXXXXXXXXX&message=hello there&format=json

**HTTP API Specification**

The API parameter specifications are described in the following sections

**Mandatory Parameters**

The mandatory parameters in the HTTP API are tabulated below:


**Optional Parameters**

The optional parameters in the HTTP API are tabulated below:

```
Name Parameter Description Expected Values
```
```
unicode unicode Tuon^ iscpoedceif fyo^ trhmaat^ tt.he^ message^ to^ be^ sent^ is^ in 2
```
```
Template ID tempid To^ specify^ that^ the^ message^ to^ be^ sent
with template data.
Example : 1 , 2 , 101
```
```
Schedule
time
time Date and time for scheduling an SMS
```
```
EX Format: YYYY-MM-DD
HH:MM:SS OR YYYY-MM-DD
HH:MM AM/PM
Like : 2016 - 12 - 06 04 : 45 pm
```
```
flash flash To^ specify^ that^ the^ message^ is^ to^ be^ sent^ in
the flash format.
1
```
```
Short Link shortlink
```
```
To specify that the message to be sent
contain short link and message body must
be contain short link "tx 5 .in/xyz/xxxxxxx".
```
```
1
```
```
Original URL originalurl Treod^ sipreeccti foyn^ t hcalict^ kw.hich^ url^ you^ want^ to TEhxe: w^ uwrl^ wy.oeux^ awmapntle^ t.oco^ hmit
```
```
Response
Type
format Othuistp vuatr^ fiaobrmleat^ should^ be^ as^ specified^ by
```
```
Output format should be
as specified by this
variable
```
**Example Responses**

**JSON**

```
{
"status": "OK",
"data": [
{
"id": " 32 - 1 ",
"mobile": " 918800852106 ",
"status": "SUBMITTED"
},
{
"id": " 32 - 2 ",
"mobile": " 919004674356 ",
"status": "SUBMITTED"
},
{
"id": " 32 - 3 ",
"mobile": " 918471015383 ",
"status": "SUBMITTED"
}
],
"msgid" => " 9813100982 "
"message": "message Submitted successfully"
}
```

```
status It indicates the success or failure of your request.
```
```
message It indicates the success or failure message.
```
```
data All the response is wrapped in side data
```
```
mobile Mobile number the sms will be sent
```
```
status status of the message
```
```
msgid message id of the sent message
```
**PHP**

```
{
"status": "OK",
"data": [
{
"id": " 32 - 1 ",
"mobile": " 918800852106 ",
"status": "SUBMITTED"
},
{
"id": " 32 - 2 ",
"mobile": " 919004674356 ",
"status": "SUBMITTED"
},
{
"id": " 32 - 3 ",
"mobile": " 918471015383 ",
"status": "SUBMITTED"
}
],
"msgid" => " 9813100982 "
"message": "message Submitted successfully"
}
```
**Response Data**


```
STATUS MESSAGE
```
```
AZQ 01 Kindly provide apikey
```
```
AZQ 02 Invalid Api Key
```
```
AZQ 03 Invalid user OR user is deactivated
```
```
AZQ 04 Invalid route
```
```
AZQ 05 Invalid senderid
```
```
AZQ 06 No message found
```
```
AZQ 07 Schedule Datetime can't less than current time
```
```
AZQ 08 Invalid datetime format
```
```
AZQ 09 No numbers found
```
```
AZQ 10 You have insufficient credit
```
```
AZQ 12 Message campaign failed
```
```
AZQ 13 There is no numbers to send sms
```
```
AZQ 14 You have not provided shortlink value
```
```
AZQ 15 You have not provided Original Url
```
```
AZQ 16 You have not added tracking URL in messages content
```
```
AZQ 17 Invalid shortlink value
```
**API Error Codes**

The common error codes received while using the API to send an SMS is in the below format :


```
Name Parameter Description Expected Values
```
```
API Key apikey
API/Working key generated from
your SMS Account
```
```
Alphanumeric working key
generated from web panel
```
```
Source source Source assigned to your account Source you have
```
```
Mobile number number
```
```
Mobile number to which the SMS is
to be sent. Also provide multiple
numbers in comma separated
format.
```
```
Mobile number like XXXXXXXXX
OR 98908 XXXXX OR
XXXXXXXXX, 98908 XXXXX
```
```
Message message Message to be sent
Message text which is URL
encoded.
```
### 9. WhatsApp SMS API

**HTTP API Specification**

Add nearly any HTML within, even for linked list groups like the one below.

**Sending An SMS**

[http://msg.mtalkz.com/V](http://msg.mtalkz.com/V) 2 /http-waapi.php?

apikey=XXXXXXXXXXXXXXXX&source=XXXXXX&number=XXXXXXXXXXX,

XXXXXXXXXXX,XXXXXXXXXXX&message=hello there&format=json

**HTTP API Specification**

The API parameter specifications are described in the following sections

**Mandatory Parameters**

The mandatory parameters in the HTTP API are tabulated below:


**Optional Parameters**

The optional parameters in the HTTP API are tabulated below:

**Example Responses**

```
Name Parameter Description Expected Values
```
```
Schedule time time
Date and time for scheduling an
SMS
```
```
EX Format: YYYY-MM-DD
HH:MM:SS OR YYYY-MM-DD
HH:MM AM/PM
Like : 2020 - 12 - 06 04 : 45 pm
```
```
Response Type format
Output format should be as
specified by this variable.
```
```
PHP/JSON. Default response will
be in JSON
```
**JSON**

```
{
"status": "OK",
"data": [
{
"id": " 32 - 1 ",
"mobile": " 880 XXXXXXX",
"status": "SUBMITTED"
},
{
"id": " 32 - 2 ",
"mobile": " 900 XXXXXXX",
"status": "SUBMITTED"
},
{
"id": " 32 - 3 ",
"mobile": " 847 XXXXXXX",
"status": "SUBMITTED"
}
],
"msgid" => " 9813100982 "
"message": "message Submitted successfully"
}
```

```
status It indicates the success or failure of your request.
```
```
message It indicates the success or failure message.
```
```
data All the response is wrapped in side data
```
```
mobile Mobile number the sms will be sent
```
```
status status of the message
```
```
msgid message id of the sent message
```
**PHP**

```
Array
(
[status] => OK
[data] => Array
(
[ 0 ] => Array
(
[id] => 34 - 1
[mobile] => 880 XXXXXXX
[status] => SUBMITTED
)
```
```
[ 1 ] => Array
(
[id] => 34 - 2
[mobile] => 900 XXXXXXX
[status] => SUBMITTED
)
```
```
[ 2 ] => Array
(
[id] => 34 - 3
[mobile] => 847 XXXXXXX
[status] => SUBMITTED
)
```
```
)
[msgid] => 981 XXXXXXX
[message] => message Submitted successfully
)
```
```
{
"status":"AZQ 02 ",
"message":"Invalid Api Key"
}
```
**Error Response**

**Response Data**


```
STATUS MESSAGE
```
```
AZQ 01 Kindly provide apikey
```
```
AZQ 02 Invalid Api Key
```
```
AZQ 03 Invalid user OR user is deactivated
```
```
AZQ 04 Invalid route
```
```
AZQ 05 Invalid source
```
```
AZQ 06 No message found
```
```
AZQ 07 Schedule Datetime can't less than current time
```
```
AZQ 08 Invalid datetime format
```
```
AZQ 09 No numbers found
```
```
AZQ 10 You have insufficient credit
```
```
AZQ 12 Message campaign failed
```
```
AZQ 13 There is no numbers to send sms
```
**API Error Codes**

The common error codes received while using the API to send an SMS is in the below format


```
Name Parameter Description Expected Values
```
```
API Key apikey
API/Working key generated
from your SMS Account
```
```
Alphanumeric working key
generated from web panel
```
```
Name Parameter Description Expected Values
```
```
Template id templateid
Template id associated
with template.
```
```
Specify template id to get
details
```
### 10. Template API

**HTTP Template API Specification**

Add nearly any HTML within, even for linked list groups like the one below.

**Getting Template Details**

[http://msg.mtalkz.com/V](http://msg.mtalkz.com/V) 2 /http-template-api.php?apikey=XXXXXXXXXXXXXXXX

**HTTP API Specification**

The API parameter specifications are described in the following sections

**Mandatory Parameters**

The mandatory parameters in the HTTP API are tabulated below:

**Optional Parameters**

The optional parameters in the HTTP API are tabulated below


```
status It indicates the success or failure of your request.
```
```
message It indicates the success or failure message.
```
```
data All the response is wrapped in side data
```
**Example Responses**

**JSON**

```
{
"status": true,
"data": [
{
"templateName":"Test Template 1 ",
"peId":" 110235 XXXXXXXXXXXX",
"templateId":" 1107159 XXXXXXXXXXX",
"unicodeType":"normal",
"templateData":"Dear {#var#} thanks 1 .",
"status":"Active"
},
{
"templateName":"Test Template 2 ",
"peId":" 110235 XXXXXXXXXXXX",
"templateId":" 1107159 XXXXXXXXXXX",
"unicodeType":"normal",
"templateData":"Dear {#var#} thanks 2 .",
"status":"Active"
}
],
"message": "Success"
}
```
```
{
"status":"AZQ 01 ",
"message":"Kindly provide apikey"
}
```
**Error Response**

**Response Data**


```
Name Parameter Description Expected Values
```
```
API Key apikey
API/Working key generated
from your SMS Account
```
```
Alphanumeric working key
generated from web panel
```
### 11. Sender ID API

**HTTP Senderid API Specification**

Add nearly any HTML within, even for linked list groups like the one below.

**Getting Senderid**

[http://msg.mtalkz.com/V](http://msg.mtalkz.com/V) 2 /http-senderid-api.php?apikey=XXXXXXXXXXXXXXXX

**HTTP API Specification**

The API parameter specifications are described in the following sections

**Mandatory Parameters**

The mandatory parameters in the HTTP API are tabulated below:

**Example Responses**

**JSON**

**Error Response**

```
{
"status": true,
"data": [
{
"senderid":"XXXXXX",
"status":"Active"
},
{
"senderid":"XXXXXX",
"status":"Active"
}
],
"message": "Success"
}
```
```
{
"status":"AZQ 01 ",
"message":"Kindly provide apikey"
}
```

```
status It indicates the success or failure of your request.
```
```
message It indicates the success or failure message.
```
```
data All the response is wrapped in side data
```
```
STATUS MESSAGE
```
```
AZQ 01 Kindly provide apikey
```
```
AZQ 02 Invalid Api Key
```
```
AZQ 03 Invalid user OR user is deactivated
```
**Response Data**

**API Error Codes**

The common error codes received while using the API to send an SMS is in the below format :



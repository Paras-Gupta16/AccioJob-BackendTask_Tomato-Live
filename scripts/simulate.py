#!/usr/bin/env python3
import json
import random
import sys
import urllib.request

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080"


def call(path, payload=None, token=None):
    data = None if payload is None else json.dumps(payload).encode()
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = "Bearer " + token
    request = urllib.request.Request(BASE + path, data=data, headers=headers, method="POST")
    with urllib.request.urlopen(request, timeout=10) as response:
        body = response.read()
        return json.loads(body) if body else {}


password = "Simulator123!"
customer = "sim-customer@example.com"
call("/app/customer/register", {"name": "Simulator Customer", "email": customer, "phoneNo": "1000000000", "password": password})
customer_login = call("/app/api/login", {"username": customer, "password": password})
customer_token = customer_login["JwtToken"]

riders = []
for index in range(100):
    email = f"sim-rider-{index}@example.com"
    call("/app/rider/register", {"name": f"Simulator Rider {index}", "email": email,
                                "phoneNo": f"20{index:08d}", "password": password})
    login = call("/app/api/login", {"username": email, "password": password})
    riders.append((email, login["JwtToken"]))

for index, (_, token) in enumerate(riders):
    call("/api/riders/location", {
        "longitude": random.uniform(-180, 180),
        "latitude": random.uniform(-90, 90)
    }, token)

for index in range(200):
    call("/api/orders", {
        "restaurantId": f"restaurant-{index % 20}",
        "items": [f"item-{index % 10}"],
        "totalAmount": 100 + index
    }, customer_token)

print("Created 100 riders and 200 orders")

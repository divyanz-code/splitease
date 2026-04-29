#!/usr/bin/env python3
"""End-to-end API test for SplitEase backend."""
import requests
import json

BASE = "http://localhost:5001/api"

def test_api():
    print("=" * 60)
    print("SplitEase API - End-to-End Test")
    print("=" * 60)

    # 1. Register John
    print("\n📝 1. Registering John...")
    r = requests.post(f"{BASE}/auth/register", json={
        "username": "john", "email": "john@example.com",
        "password": "pass123", "display_name": "John Doe"
    })
    assert r.status_code == 201, f"Register failed: {r.text}"
    token1 = r.json()["access_token"]
    print(f"   ✅ John registered (ID: {r.json()['user']['id']})")

    # 2. Register Jane
    print("\n📝 2. Registering Jane...")
    r = requests.post(f"{BASE}/auth/register", json={
        "username": "jane", "email": "jane@example.com",
        "password": "pass123", "display_name": "Jane Smith"
    })
    assert r.status_code == 201, f"Register failed: {r.text}"
    token2 = r.json()["access_token"]
    print(f"   ✅ Jane registered (ID: {r.json()['user']['id']})")

    # 3. Register Bob
    print("\n📝 3. Registering Bob...")
    r = requests.post(f"{BASE}/auth/register", json={
        "username": "bob", "email": "bob@example.com",
        "password": "pass123", "display_name": "Bob Wilson"
    })
    assert r.status_code == 201
    token3 = r.json()["access_token"]
    print(f"   ✅ Bob registered (ID: {r.json()['user']['id']})")

    h1 = {"Authorization": f"Bearer {token1}"}
    h2 = {"Authorization": f"Bearer {token2}"}
    h3 = {"Authorization": f"Bearer {token3}"}

    # 4. Login test
    print("\n🔐 4. Testing login...")
    r = requests.post(f"{BASE}/auth/login", json={
        "email": "john@example.com", "password": "pass123"
    })
    assert r.status_code == 200
    print(f"   ✅ Login successful: {r.json()['message']}")

    # 5. Create group
    print("\n👥 5. Creating group 'Roommates'...")
    r = requests.post(f"{BASE}/groups", headers=h1, json={
        "name": "Roommates", "description": "Shared apartment expenses",
        "category": "home", "member_ids": [2, 3]
    })
    assert r.status_code == 201, f"Create group failed: {r.text}"
    group = r.json()["group"]
    print(f"   ✅ Group created: {group['name']} ({group['member_count']} members)")

    # 6. List groups
    print("\n📋 6. Listing John's groups...")
    r = requests.get(f"{BASE}/groups", headers=h1)
    assert r.status_code == 200
    groups = r.json()["groups"]
    print(f"   ✅ Found {len(groups)} group(s): {[g['name'] for g in groups]}")

    # 7. Add expense - Equal split ($120 groceries, John pays)
    print("\n💰 7. Adding expense: $120 Groceries (equal split, John pays)...")
    r = requests.post(f"{BASE}/groups/1/expenses", headers=h1, json={
        "amount": 120, "description": "Weekly Groceries",
        "category": "food", "split_type": "equal"
    })
    assert r.status_code == 201, f"Add expense failed: {r.text}"
    expense = r.json()["expense"]
    print(f"   ✅ Expense added: ${expense['amount']} - {expense['description']}")
    print(f"      Splits: {[(s['display_name'], s['amount_owed']) for s in expense['splits']]}")

    # 8. Add expense - Unequal split ($90 electric bill, Jane pays)
    print("\n💰 8. Adding expense: $90 Electric Bill (unequal split, Jane pays)...")
    r = requests.post(f"{BASE}/groups/1/expenses", headers=h2, json={
        "amount": 90, "description": "Electric Bill",
        "category": "utilities", "split_type": "unequal",
        "splits_data": {"1": 20, "2": 50, "3": 20}
    })
    assert r.status_code == 201, f"Add expense failed: {r.text}"
    expense = r.json()["expense"]
    print(f"   ✅ Expense added: ${expense['amount']} - {expense['description']}")
    print(f"      Splits: {[(s['display_name'], s['amount_owed']) for s in expense['splits']]}")

    # 9. Add expense - Percentage split ($60 dinner, Bob pays)
    print("\n💰 9. Adding expense: $60 Dinner (percentage split, Bob pays)...")
    r = requests.post(f"{BASE}/groups/1/expenses", headers=h3, json={
        "amount": 60, "description": "Team Dinner",
        "category": "food", "split_type": "percentage",
        "splits_data": {"1": 40, "2": 30, "3": 30}
    })
    assert r.status_code == 201, f"Add expense failed: {r.text}"
    expense = r.json()["expense"]
    print(f"   ✅ Expense added: ${expense['amount']} - {expense['description']}")
    print(f"      Splits: {[(s['display_name'], s['amount_owed']) for s in expense['splits']]}")

    # 10. Get group balances
    print("\n📊 10. Getting group balances...")
    r = requests.get(f"{BASE}/groups/1/balances", headers=h1)
    assert r.status_code == 200
    data = r.json()
    print(f"   Total expenses: ${data['total_expenses']}")
    print(f"   Balances:")
    for b in data["balances"]:
        symbol = "+" if b["balance"] > 0 else ""
        print(f"      {b['display_name']}: {symbol}${b['balance']:.2f} ({b['status']})")
    print(f"   Simplified debts:")
    for d in data["simplified_debts"]:
        print(f"      {d['from_user_name']} → {d['to_user_name']}: ${d['amount']:.2f}")

    # 11. Get overall balances for John
    print("\n📊 11. Getting John's overall balances...")
    r = requests.get(f"{BASE}/balances", headers=h1)
    assert r.status_code == 200
    data = r.json()
    print(f"   Total owed to John: ${data['total_owed_to_you']}")
    print(f"   Total John owes: ${data['total_you_owe']}")
    print(f"   Net balance: ${data['net_balance']}")

    # 12. Record settlement
    print("\n🤝 12. Recording settlement: Jane pays John $30...")
    r = requests.post(f"{BASE}/settlements", headers=h2, json={
        "group_id": 1, "to_user_id": 1, "amount": 30,
        "notes": "Partial settlement for groceries"
    })
    assert r.status_code == 201, f"Settlement failed: {r.text}"
    print(f"   ✅ Settlement recorded: ${r.json()['settlement']['amount']}")

    # 13. Get updated balances
    print("\n📊 13. Updated balances after settlement...")
    r = requests.get(f"{BASE}/groups/1/balances", headers=h1)
    data = r.json()
    for b in data["balances"]:
        symbol = "+" if b["balance"] > 0 else ""
        print(f"      {b['display_name']}: {symbol}${b['balance']:.2f} ({b['status']})")

    # 14. Transaction history
    print("\n📜 14. Getting transaction history...")
    r = requests.get(f"{BASE}/groups/1/history", headers=h1)
    assert r.status_code == 200
    history = r.json()["history"]
    for item in history:
        if item["type"] == "expense":
            print(f"      💰 {item['description']}: ${item['amount']} (by {item.get('payer_name', 'N/A')})")
        else:
            print(f"      🤝 {item['description']}: ${item['amount']}")

    print("\n" + "=" * 60)
    print("✅ ALL TESTS PASSED! Backend is fully operational.")
    print("=" * 60)

if __name__ == "__main__":
    test_api()

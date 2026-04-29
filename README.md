# 💰 SplitEase - Expense Sharing Application

> **Split expenses, not friendships** — A full-stack expense sharing app similar to Splitwise

## 🏗️ Architecture

```
splitwise-clone/
├── backend/                 # Python Flask REST API
│   ├── app.py              # Flask application factory
│   ├── extensions.py       # Shared Flask extensions (SQLAlchemy, JWT)
│   ├── config.py           # Environment-based configuration
│   ├── models/             # SQLAlchemy ORM models
│   │   ├── user.py         # User model with password hashing
│   │   ├── group.py        # Group + GroupMember models
│   │   ├── expense.py      # Expense + ExpenseSplit models
│   │   └── settlement.py   # Settlement model
│   ├── routes/             # REST API endpoints
│   │   ├── auth.py         # Register, login, profile, user search
│   │   ├── groups.py       # Group CRUD, member management
│   │   ├── expenses.py     # Expense CRUD with split calculations
│   │   ├── balances.py     # Balance computation & debt simplification
│   │   └── settlements.py  # Settlement recording & transaction history
│   ├── requirements.txt
│   └── test_e2e.py         # End-to-end API test suite
│
└── android/                 # Kotlin Android App (MVVM)
    └── app/src/main/
        ├── java/com/splitease/
        │   ├── SplitEaseApp.kt              # Application class
        │   ├── data/
        │   │   ├── local/                   # Room database (offline cache)
        │   │   │   ├── AppDatabase.kt
        │   │   │   ├── dao/                 # Data Access Objects
        │   │   │   └── entities/            # Room entities
        │   │   ├── remote/                  # Retrofit API client
        │   │   │   ├── api/
        │   │   │   │   ├── ApiService.kt    # Retrofit interface
        │   │   │   │   └── RetrofitClient.kt
        │   │   │   └── dto/                 # Data Transfer Objects
        │   │   └── repository/              # Repository pattern
        │   │       ├── AuthRepository.kt
        │   │       ├── GroupRepository.kt
        │   │       └── ExpenseRepository.kt
        │   ├── ui/                          # Activities & Adapters
        │   │   ├── auth/                    # Login & Register
        │   │   ├── dashboard/               # Main dashboard
        │   │   ├── groups/                  # Group create & detail
        │   │   └── expenses/                # Add expense & list
        │   ├── viewmodel/                   # MVVM ViewModels
        │   │   ├── AuthViewModel.kt
        │   │   ├── GroupViewModel.kt
        │   │   └── ExpenseViewModel.kt
        │   └── utils/                       # Utilities
        └── res/                             # Android resources
```

## 🚀 Getting Started

### Backend (Flask API)

```bash
cd backend

# Create virtual environment
python3 -m venv venv
source venv/bin/activate

# Install dependencies
pip install -r requirements.txt

# Run the server
python app.py
# Server starts at http://localhost:5001

# Run E2E tests
python test_e2e.py
```

### Android App

1. Open the `android/` folder in **Android Studio**
2. Sync Gradle dependencies
3. Update `BASE_URL` in `Constants.kt` if the backend is not on `localhost`
4. Build and run on an emulator or device

> **Note**: The emulator uses `10.0.2.2` to reach the host machine's `localhost`.

## 🔌 API Reference

### Authentication
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| `POST` | `/api/auth/register` | ❌ | Register new user |
| `POST` | `/api/auth/login` | ❌ | Login & get JWT |
| `GET` | `/api/auth/profile` | ✅ | Get profile |
| `PUT` | `/api/auth/profile` | ✅ | Update profile |
| `GET` | `/api/auth/search?q=` | ✅ | Search users |

### Groups
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| `POST` | `/api/groups` | ✅ | Create group |
| `GET` | `/api/groups` | ✅ | List my groups |
| `GET` | `/api/groups/:id` | ✅ | Group details |
| `PUT` | `/api/groups/:id` | ✅ | Update group (admin) |
| `DELETE` | `/api/groups/:id` | ✅ | Delete group (creator) |
| `POST` | `/api/groups/:id/members` | ✅ | Add member |
| `DELETE` | `/api/groups/:id/members/:uid` | ✅ | Remove member |

### Expenses
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| `POST` | `/api/groups/:id/expenses` | ✅ | Add expense |
| `GET` | `/api/groups/:id/expenses` | ✅ | List expenses |
| `GET` | `/api/expenses/:id` | ✅ | Expense details |
| `PUT` | `/api/expenses/:id` | ✅ | Update expense |
| `DELETE` | `/api/expenses/:id` | ✅ | Delete expense |

### Balances & Settlements
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| `GET` | `/api/groups/:id/balances` | ✅ | Group balances |
| `GET` | `/api/balances` | ✅ | Overall balances |
| `POST` | `/api/settlements` | ✅ | Record settlement |
| `GET` | `/api/groups/:id/settlements` | ✅ | List settlements |
| `GET` | `/api/groups/:id/history` | ✅ | Transaction history |

## 🧮 Split Types

### Equal Split
Divides the expense equally among all participants.
```json
{"amount": 120, "split_type": "equal"}
// 3 participants → $40 each
```

### Unequal Split
Custom amount per participant (must sum to total).
```json
{"amount": 90, "split_type": "unequal",
 "splits_data": {"1": 20, "2": 50, "3": 20}}
```

### Percentage Split
Each participant pays a percentage (must sum to 100%).
```json
{"amount": 60, "split_type": "percentage",
 "splits_data": {"1": 40, "2": 30, "3": 30}}
```

## 🛠️ Tech Stack

| Component | Technology |
|-----------|-----------|
| Backend | Python 3, Flask, SQLAlchemy |
| Auth | JWT (Flask-JWT-Extended) |
| Database | SQLite (dev) |
| Android | Kotlin, MVVM, ViewBinding |
| Local DB | Room (offline cache) |
| Network | Retrofit + OkHttp |
| UI | Material Design 3 |

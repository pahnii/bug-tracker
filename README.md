
# Offline-First Bug Tracker

## Project Overview

An offline-first Android Bug Tracker developed for
CS 4405 – Mobile Applications.

The application enables users to create, retrieve,
update and delete software bug tickets without
requiring continuous internet connectivity.

Local changes are synchronized with a Python Flask
backend when network connectivity is restored.

## Features

- Create, view, update and delete bug tickets
- Offline local storage
- Bug priority management
- Bug status management
- Automatic synchronization
- Manual synchronization
- Background retry using WorkManager
- Persistent SQLite storage
- Revision-based conflict detection
- Tombstone deletion
- Form state preservation

## Technologies Used

- Kotlin
- Android Studio
- Jetpack Compose
- Room Database
- SQLite
- Retrofit
- WorkManager
- ViewModel
- SavedStateHandle
- Python
- Flask
- Git and GitHub

## Project Structure

- app/ : Android application source code
- backend/ : Python Flask REST API
- gradle/ : Gradle configuration
- app/schemas/ : Room database schemas

## Backend Setup

From the project root, run:

    cd backend
    python3 -m venv .venv
    source .venv/bin/activate
    python -m pip install -r requirements.txt
    python server.py

The backend runs at:

    http://127.0.0.1:5000/

## Android Setup

1. Open the project in Android Studio.
2. Synchronize Gradle dependencies.
3. Create or start an Android emulator.
4. Start the Python Flask backend.
5. Build and run the Android application.

The Android emulator communicates with the backend
using http://10.0.2.2:5000/.

## REST API Endpoints

- GET /issues
- POST /issues
- PUT /issues/{id}
- DELETE /issues/{id}

## Offline Functionality

Tickets are initially stored in the Room database.
Pending modifications are synchronized through
Retrofit and WorkManager when connectivity
becomes available.

## Testing

The application was manually tested for:

- Offline ticket creation
- Offline ticket editing
- Offline ticket deletion
- Synchronization after reconnection
- Persistent storage
- Screen rotation
- Automatic retry after server failure

## Limitations

This project is an educational prototype.

Production deployment would require authentication,
HTTPS, stronger concurrency safeguards, automated
integration tests and a complete conflict-resolution
interface.

## Author

PHEEY NII-GOMEZ

CS 4405 – Mobile Applications

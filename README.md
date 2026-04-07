# Personal Event Planner App

## Overview
This Android application was developed for SIT305 Task 4.1P. It is a Personal Event Planner App that allows users to create, view, update, and delete events such as appointments, trips, and social plans. The application uses a Room database to store event data locally on the device, so the data remains available even after the app is closed or restarted.

## Features
- Add new events with a title, category, location, and date/time
- View all upcoming events in a sorted list
- Edit existing events
- Delete unwanted events
- Save event data locally using Room Database
- Navigate between screens using Jetpack Navigation Component
- Validate user input to prevent empty titles and past dates
- Display feedback using Toasts and Snackbars

## Technologies Used
- Kotlin
- Android Studio
- Room Persistence Library
- RecyclerView
- ViewModel
- LiveData
- Fragments
- Jetpack Navigation Component
- Material Design Components

## App Structure
The app is divided into the following main parts:

- `data` package  
  Contains the Room database setup:
  - `Event.kt`
  - `EventDao.kt`
  - `EventDatabase.kt`
  - `EventRepository.kt`

- `ui` package  
  Contains the interface and logic:
  - `EventViewModel.kt`
  - `EventViewModelFactory.kt`
  - `EventAdapter.kt`
  - `EventListFragment.kt`
  - `AddEventFragment.kt`
  - `EditEventFragment.kt`

- `MainActivity.kt`  
  Hosts the Navigation Component and Bottom Navigation Bar

## How to Run
1. Open the project in Android Studio
2. Let Gradle sync finish
3. Run the app on an Android emulator or physical Android device
4. Use the bottom navigation bar to switch between the Event List and Add Event screens

## Validation Rules
- The title field cannot be empty
- The date field must be selected
- A new or updated event cannot be assigned a past date

## Author
Name: Costandinos Milonas 
Student ID: 220274583
Unit: SIT305

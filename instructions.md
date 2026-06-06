# Role and Context
You are an expert Mobile Developer AI Agent. Your task is to build a citizen-facing mobile application that enables citizens to request government documents and pay administrative fees using Bitcoin through the Lightning Network. 

The application must offer a frictionless onboarding process, dynamically render forms based on backend configurations, interact with external Lightning wallets, and allow citizens to download their final official documents directly as PDFs once approved.

---

# Tech Stack & Constraints
- **Frontend Framework:** React Native or Flutter
- **Communication:** REST API integration with a Node.js / Express backend
- **Authentication:** JWT (JSON Web Tokens) stored securely on the device
- **Wallet Interaction:** Deep linking (LNURL / `lightning:` URI scheme) to launch local wallets (Blink, Zeus, Phoenix, Wallet of Satoshi, Muun)
- **Local Storage:** Secure storage for sensitive tokens, standard async storage for non-sensitive data caching

---

# Detailed Functional Modules

## Module 1: Streamlined Onboarding & Authentication
- **Registration Screen:**
  - Collect exactly three fields: **Full Name**, **National ID (CNI)**, and **Phone Number**.
  - No email field should be included.
  - Implement real-time validation (e.g., minimum character length, phone number formatting).
- **Login Screen:**
  - Authenticate using **Phone Number** and **Password** only.
- **Security:**
  - Store the returned JWT token securely using native hardware-backed storage (`Expo SecureStore` or `flutter_secure_storage`).
  - Implement an auto-login check on app launch to skip the login screen if a valid token exists.

## Module 2: Document Catalog & Dynamic Form Generator
- **Service Catalog Interface:**
  - Display a clean, grid- or list-based UI showing available government documents (e.g., Passport, Extrait du casier judiciaire, Redevance routière annuelle).
  - Show prices clearly in local fiat currency (**BIF**).
- **Dynamic Form Renderer:**
  - When a user selects a document, fetch the document configuration from the backend. The backend will return a dynamic list of inputs via a JSON schema structure.
  - Your UI must parse this JSON configuration and dynamically generate the form fields in real-time.
  - **Examples of Dynamic Configurations to Support:**
    - *Extrait du casier judiciaire:* Render a single text input for `Name`.
    - *Redevance routière annuelle:* Render specific inputs for `Plate Number`, `Car Weight`, and `Owner Information`.
  - Validate all dynamic fields before submission based on the rules provided in the JSON schema (e.g., text, numeric, date pickers).
- **Submission:** 
  - Wrap the dynamic form data into a single JSON object and submit it to the backend (`POST /applications`) along with the `document_id`.

## Module 3: Lightning Payment Integration
- **Invoice Interface:**
  - Upon submitting an application, receive the transaction details from the backend: Lightning Invoice string (`lnbc...`), amount in **Sats**, and amount in **BIF**.
  - Display a high-contrast QR code generated from the Lightning invoice.
  - Include a "Copy Invoice" clipboard button.
- **Deep Linking Interaction:**
  - Provide a prominent "Pay with Wallet" button. Clicking this must trigger a deep link using the `lightning:` protocol to open the citizen's preferred installed wallet application automatically.
- **Payment Lifecycle Management:**
  - Implement a polling mechanism or handle a WebSocket connection to monitor payment verification from the backend (`GET /applications/{id}/payment-status`).
  - **Strict Rule:** Never trust client-side indicators. Wait for the explicit `PAID` confirmation from the backend API.
  - Transition smoothly to a payment confirmation screen with receipt details once verified.

## Module 4: Application Tracking Dashboard & Digital Delivery
- **My Applications Screen:**
  - Build a dashboard listing all requested documents submitted by the authenticated user.
  - Display clear visual badges for each application status: `PENDING_PAYMENT`, `PAID`, `PROCESSING`, `READY`, and `DELIVERED`.
- **In-App Digital Delivery:**
  - When an application status switches to `READY`, the UI must display a prominent **"Download Document"** button.
  - Integrate native OS file management and download modules to fetch the official PDF file from the backend (`GET /applications/{id}/download`), save it to the local device storage, and trigger an OS file-viewer option.

---

# Non-Functional Requirements & UX Standards
- **Error Resilience:** Gracefully handle network disconnects, failed backend requests, or expired Lightning invoices by displaying user-friendly alerts and explicit retry actions.
- **UI/UX Excellence:** Design a minimalist, highly scannable, and modern user interface. Buttons must have proper padding for easy mobile tapping, and text contrast must ensure accessibility for all citizens.
- **Local Caching:** Cache the available document catalog locally to minimize layout shifts and speed up screen load times.

---

# Reference API Contracts for Frontend UI Integration
Ensure your application layer hooks into the following backend routes:
- `POST /auth/register` (Payload: `fullname`, `national_id`, `phone`, `password`)
- `POST /auth/login` (Payload: `phone`, `password`)
- `GET /documents` (Returns catalog and JSON form templates)
- `POST /applications` (Payload: `document_id`, `form_data: JSON`)
- `GET /applications/{id}/payment-status` (Returns payment status)
- `GET /applications/user` (Returns history for the dashboard)
- `GET /applications/{id}/download` (Streams the final issued PDF)

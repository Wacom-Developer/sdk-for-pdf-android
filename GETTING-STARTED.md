# Wacom Ink SDK for PDF - Android

- [Wacom Ink SDK for PDF - Android](#wacom-ink-sdk-for-pdf---android)
  - [Setting up the sample application](#setting-up-the-sample-application)
    - [How to use](#how-to-use)
    - [Adding the Wacom Maven repository](#adding-the-wacom-maven-repository)
    - [Opening and building the project](#opening-and-building-the-project)
  - [Installation](#installation)
  - [Licensing](#licensing)
    - [Setting up the license](#setting-up-the-license)
  - [Operating the sample application](#operating-the-sample-application)
    - [Document and Page](#document-and-page)
    - [FormFields](#formfields)
    - [CheckBox \& radio buttons](#checkbox--radio-buttons)
    - [Signing](#signing)
    - [Text Search](#text-search)
    - [Annotation](#annotation)
    - [Bookmark](#bookmark)


The **Wacom Ink SDK for PDF** (PDF SDK) seamlessly integrates secure, biometric-powered PDF signing into any customer workflow. It is built for solution providers who need full control over their document processes.

The SDK for Android enables applications to open, inspect and modify PDFs on Android devices, and to render pages as images for display in your own app.

## Setting up the sample application

### How to use

Download the SDK from https://developer.wacom.com/developer-dashboard

- Log in using your Wacom ID
- Select **Downloads for PDF** within Download SDKs
- Select **More info** within **PDF SDK for Android**
- Accept the End User License Agreement
- Copy the Maven repository URL shown on the page

The SDK is delivered as the `com.wacom.pdf.sdk:wacom-pdf-sdk` library, from Wacom's Maven repository. The repository URL includes your access token, which gives you access to the repository. The same page also explains how to generate your evaluation or commercial license.
<!-- TODO: confirm the Dashboard steps and wording once the PDF SDK page is live -->

### Adding the Wacom Maven repository

The sample application reads the repository URL from a `local.properties` file in the `PDFSampleAndroid` folder.
<!-- TODO: confirm the repository URL format (access token included in the URL) with the PO before release -->

Create `PDFSampleAndroid/local.properties` if it does not exist yet, and add the following lines:

```properties
repositoryUrl=<REPOSITORY_URL>
licenseKey=<LICENSE_KEY>
```

Replace `<REPOSITORY_URL>` with the Maven repository URL from the Developer Dashboard. `<LICENSE_KEY>` is described in [Setting up the license](#setting-up-the-license).

[`settings.gradle.kts`](PDFSampleAndroid/settings.gradle.kts) adds `repositoryUrl` as a Maven repository, so that Gradle can download the `wacom-pdf-sdk` dependency.

`local.properties` is excluded from source control by `.gitignore`. The repository URL contains your access token, so do not commit it to source control.

### Opening and building the project

- Clone or download this sample repository.
- Open the `PDFSampleAndroid` folder (not the repository root) in Android Studio.
- Add the repository URL and your license to `local.properties`, as described in [Adding the Wacom Maven repository](#adding-the-wacom-maven-repository).
- Let Android Studio sync the project. If the `wacom-pdf-sdk` dependency cannot be resolved, check the `repositoryUrl` value in `local.properties`.
- Build and run the `app` module on a device or emulator.

## Installation

The sample application requires:

- A recent version of Android Studio, with the Android SDK installed (the project compiles against `compileSdk = 36`)
- A device or emulator running Android 7.1 (API 25) or later, which is the minimum SDK supported

No separate SDK installer is needed — the SDK itself is delivered as the `com.wacom.pdf.sdk:wacom-pdf-sdk` Gradle dependency declared in [`gradle/libs.versions.toml`](PDFSampleAndroid/gradle/libs.versions.toml) and referenced from `app/build.gradle.kts`, and is restored automatically when the project is built (see [Opening and building the project](#opening-and-building-the-project)).

## Licensing

A valid license is needed to use the Wacom Ink SDK for PDF. Without one, calls into the SDK fail with a license error.

The license is supplied as a JWT text string, and is either:

- An evaluation license, which adds an "Evaluation" watermark to the documents that the SDK opens
- A commercial license

### Setting up the license

The PDF SDK is provided as part of a bundle with the **Wacom Ink SDK for signatures** and the **Wacom Ink SDK for multi-display**. It is not available as an independent product.

- **Evaluation license:** on the [License keys](https://developer.wacom.com/en-us/developer-dashboard/license-keys) page of the Developer Dashboard, select **Generate Evaluation License** for the Wacom Ink SDK for signatures **or** the Wacom Ink SDK for multi-display. This license includes the full PDF SDK.
- **Commercial license:** contact your regional Wacom Sales representative, through https://developer.wacom.com/.

Once you have a valid license, add it to the sample application:

1. Open `PDFSampleAndroid/local.properties`, which you created in [Adding the Wacom Maven repository](#adding-the-wacom-maven-repository).
2. Set `licenseKey` to the license string.

When the project is built, [`app/build.gradle.kts`](PDFSampleAndroid/app/build.gradle.kts) makes the license available as `BuildConfig.LICENSE_KEY`. [`ActivityViewModel`](PDFSampleAndroid/app/src/main/java/com/wacom/pdfsample/viewmodel/ActivityViewModel.kt) holds it as the current license.

You can also view or replace the license while the app is running, without rebuilding. On the Home screen, tap the key icon in the top app bar to open the **Set License** dialog.

![The Set License dialog of the sample application](media/license.png)

Each helper class in the `pdfhelpers` folder receives the license as a `licenseContent` parameter and applies it after loading the document, for example in [`PDFDocumentInfo.kt`](PDFSampleAndroid/app/src/main/java/com/wacom/pdfsample/pdfhelpers/PDFDocumentInfo.kt):

```kotlin
                    val pdfSdkEngine = if (password.isEmpty()) {
                        PDFEngine.loadDocument(ctx, pf)
                    } else {
                        PDFEngine.loadDocument(ctx, pf, password)
                    }
                    pdfSdkEngine.setLicense(licenseContent)
```

If the license is invalid or has expired, the helper functions report a license error.

Now you may use any of the API functions, calling them directly from the `PDFEngine` object. You can see these functions in more detail [on our developer documentation site here.](https://developer-docs.wacom.com/docs/sdk-for-pdf/api/)

## Operating the sample application

When you run the app, the Home screen (**PDF Tools**) opens. It has a PDF file picker and password field at the top, and a set of cards below them, each opening a screen that demonstrates a different area of the SDK.

![The Home screen of the sample application](media/homepage.png)

To use the sample application:

1. Select a PDF file using the folder icon next to **Select PDF File**. This opens the system file picker, filtered to PDF documents.
2. Enter the document's **Password**, if it has one.
3. Tap a card to open its screen, fill in the relevant fields (page number, coordinates, field names, etc.) and tap the corresponding button.
4. Where an operation produces an updated PDF, the file is written to the device's **Downloads** folder.

### Document and Page

View document info, number of pages, page sizes, file permissions and hash information; render a page to an image; get a page's orientation; add, move or remove pages.

![The Document and Page screen of the sample application](media/document-page.png)

### FormFields

Read all form fields and signatures in a document; add or update text fields and date fields; add an empty signature field; remove a form field.

![The FormFields screen of the sample application](media/formfield.png)

### CheckBox & radio buttons

Add or update checkbox and radio button form fields.

![The CheckBox & radio buttons screen of the sample application](media/checkbox-radio.png)

### Signing

Sign a document against an existing or a new signature field, with or without automatic rendering of the signature, using the bundled demo `.p12` certificate.

![The Signing screen of the sample application](media/signing.png)

### Text Search

Search for text within the document, with case-sensitive and whole-word options.

![The Text Search screen of the sample application](media/text-search.png)

### Annotation

Read existing annotations, ink annotations and sticky notes; add freehand ink annotations or sticky notes; remove annotations.

![The Annotation screen of the sample application](media/annotation.png)

### Bookmark

Read all bookmarks in the document.

For a full breakdown of the sample application, please consult the dedicated section of our Developer Documentation page [here.](https://developer-docs.wacom.com/docs/sdk-for-pdf/overview)

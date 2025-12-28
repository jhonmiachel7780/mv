# Cloudstream Example Extension

This is a complete example repository for building a [Cloudstream](https://github.com/recloudstream/cloudstream) extension. It includes a `DemoProvider` that targets a public domain video site (Archive.org) as a demonstration.

## Features with this Template
- **Search**: Fully implemented search using Jsoup.
- **Home Page**: Displays featured content or categories.
- **Video Extraction**: Extracts video links directly from the source.
- **Settings**: Basic settings integration (if needed).

## Project Structure
- `app/src/main/kotlin/.../DemoProvider.kt`: The main logic for scraping and video extraction.
- `app/src/main/kotlin/.../DemoPlugin.kt`: Entry point that registers the provider.
- `app/src/main/resources/manifest.json`: Extension metadata (ID, version, etc.).
- `.github/workflows/build.yml`: Automatically builds the `.cs3` extension file on push.

## Getting Started

### Prerequisites
- Android Studio (latest stable version recommended)
- JDK 17 (embedded in Android Studio)

### Build
To build the extension locally:
1. Open the project in Android Studio.
2. Open the Gradle sidebar on the right.
3. Run `cloudstram-extensions` -> `Tasks` -> `build` or just run `./gradlew make`.
4. The output file `CloudstreamExample.cs3` will be located in `app/build/`.

### Installation
1. Move the generated `.cs3` file to your phone.
2. Open Cloudstream -> Settings -> Extensions -> Developer.
3. Import the `.cs3` file.

### How to Modify
1. **Change the Target**: Open `DemoProvider.kt` and change `mainUrl` to your desired streaming site.
2. **Update Checkers**: Modify `search` and `load` methods to parse the HTML of your new target site.
3. **Dependencies**: If you need more libraries, add them to `app/build.gradle.kts`. `Jsoup` and `Cloudstream` core dependencies are already included.

## CI/CD
This repo includes a GitHub Action to automatically build your extension.
1. Push your changes to GitHub.
2. Go to the "Actions" tab.
3. Download the artifact from the latest build.

## Contributing
Feel free to fork this repository and create your own extensions!

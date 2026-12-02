# FuelWise — Java Swing Desktop App

A Java Swing recreation of the FuelWise / FuelCompare React app: the same dark palette,
navigation, station data and formulas — running as a desktop window.

## Run it

**VS Code**

1. Open the `FuelWise-Swing` folder (not the parent workspace).
2. Wait for the Java extension to finish loading (`src/main/java` and `build/` are set in
   `.vscode/settings.json`).
3. Open `src/main/java/fuelwise/Main.java` and click **Run**, or use **Run → Run FuelWise**
   (launch configuration: `fuelwise.Main`).

**Windows**

Double-click `run.bat` (compiles to `build/` and launches).

**Terminal**

```bash
javac -encoding UTF-8 -d build $(find src/main/java -name '*.java')
java -cp build fuelwise.Main
```

On Windows PowerShell:

```powershell
javac -encoding UTF-8 -d build (Get-ChildItem -Recurse src\main\java -Filter *.java).FullName
java -cp build fuelwise.Main
```

**Double-clickable JAR**

```bash
java -jar FuelWise.jar
```

Requires JDK 17 or newer. No external libraries — Swing only. There are no Maven or
Gradle files because the project builds with plain `javac`; the folder layout still follows
the standard `src/main/java` + `src/main/resources` convention.

## First screen: create an account

The app opens on a **sign-up page** before the dashboard.

- Full name, email, password (8+ characters) and confirmation are validated inline.
- Switch to **Log in** with the link under the button.
- Accounts are stored in memory for the demo (they reset when the app closes).
- Demo guest: **demo@fuelwise.ph** / **fuelwise123**
- Demo admin: **admin@fuelwise.ph** / **fuelwise123** (admin pages unlock)

After signing up or logging in, the main window opens with your initials in the header.
The selected role still controls the Admin tab.

## Screens

| Tab | What it does |
| --- | --- |
| **Map** | Station sidebar with search, fuel chips, radius (1/3/5/10 km/All), sort by price/distance/brand, transport mode. The dark **Esri/OpenStreetMap tile map** supports drag-to-pan, scroll/button zoom, recentering, a search-radius ring, brand markers with prices, clickable stations and hover tooltips. The sidebar is **resizable** — drag the divider between the station list and the map. |
| **Prices** | Sortable comparison table (click Station / Price / Distance headers) with cheapest and above-average colouring, trend column, alert hits, context menu, and the **Smart Estimator** panel (autofill from stations, gross savings, extra travel cost, net savings, worth-the-trip verdict, break-even litres). |
| **Trips** | Log a trip with vehicle, date, route, odometer, fuel, litres, station and cost; live distance / km-per-litre / cost-per-km / CO2 / trees preview with efficiency rating. Expand any trip for full details and delete it. Add vehicles from the form. |
| **Dashboard** | Distance, fuel used, spending, average efficiency, total CO2 and trees needed cards; most-visited station, preferred fuel, best trip and estimated savings; efficiency line chart, monthly spending bars, fuel-mix donut and top-stations bars. |
| **Admin & Audit Logs** | Visible only for the admin account. Approve/reject flagged price reports, add or edit stations, filter the audit trail. |

Header extras: account initials, role badge, price-alert bell with triggered-count badge,
and a share button (copies a cheapest-price summary).

## Motion and interaction

- **Buttons** animate on hover (colour lift), press (slight scale) and navigation selection.
- **Pages** fade and slide in when you switch tabs or change role.
- **Dialogs** fade in, and the alert drawer / station modal slide in over a blurred backdrop.
- **Station cards** lighten smoothly on hover.
- The map can be dragged, wheel-zoomed and clicked; the station panel width can be dragged.
- All inputs and actions validate inside `try/catch` and show inline or dialog errors.

## Design

Colours copied from the React/Tailwind theme:

| Token | Hex |
| --- | --- |
| Page background | `#1A1A2E` |
| Card / header | `#16213E` |
| Borders / inputs / dark buttons | `#0F3460` |
| Accent (active tab, primary buttons, logo) | `#E94560` |
| Muted text | `#A0AEC0` |
| Success / warning / danger | `#4ADE80` / `#FACC15` / `#F87171` |

Rounded cards, pill navigation, compact badges and uppercase micro-labels mirror the
React components (`App.tsx`, `Sidebar`, `StationCard`, `MapView`, `PriceComparison`,
`SmartEstimator`, `TripLogger`, `Dashboard`, `AdminPanel`, `AlertsPanel`,
`StationDetailModal`, `PriceReportModal`).

The sign-up page adds a gradient brand panel and a card with focus-ring inputs, inline
errors and a fade-in window animation.

## Project structure

Every class lives in the `fuelwise` package and the sources follow the standard
`src/main/java` layout. `src/main/resources` is kept for future icons, sounds or data
files; today the UI draws its own icons with Java2D, so the folder is empty apart from a
`.gitkeep` marker.

```
FuelWise-Swing/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── fuelwise/               package fuelwise
│   │   │       ├── Main.java           entry point (opens the sign-up screen)
│   │   │       ├── SignUpScreen.java   sign-up / log-in page with validation
│   │   │       ├── AccountStore.java   in-memory demo accounts
│   │   │       ├── FuelWiseFrame.java  header, nav, screen switching
│   │   │       ├── ScreenRevealPanel.java page fade/slide transition host
│   │   │       ├── UiTheme.java        palette, cards, animated buttons, dialogs, icons
│   │   │       ├── TileMapPanel.java   pan/zoom Esri dark tile map with station markers
│   │   │       ├── MapScreen.java      resizable station sidebar + map
│   │   │       ├── PricesScreen.java   comparison table
│   │   │       ├── SmartEstimatorPanel.java refuel cost estimator
│   │   │       ├── TripsScreen.java    trip list
│   │   │       ├── TripFormDialog.java new trip form + live preview
│   │   │       ├── DashboardScreen.java stats + charts
│   │   │       ├── ChartPanel.java     line / bar / donut charts
│   │   │       ├── AdminScreen.java    reports, stations, audit log
│   │   │       ├── StationDetailDialog.java station modal
│   │   │       ├── PriceReportDialog.java report / update price
│   │   │       ├── AlertsDialog.java   price alerts
│   │   │       ├── StationMeta.java    verified/pending badge
│   │   │       ├── Fuel.java           abstract fuel
│   │   │       ├── GasolineFuel.java   regular/premium, 2.31 kg CO2/L
│   │   │       ├── DieselFuel.java     2.68 kg CO2/L
│   │   │       ├── KeroseneFuel.java   2.52 kg CO2/L
│   │   │       ├── FuelTypes.java      type keys and labels
│   │   │       ├── GasStation.java     station + fuel list
│   │   │       ├── TripLog.java        trip formulas
│   │   │       ├── VehicleProfile.java vehicle types and typical km/L
│   │   │       ├── PriceAlert.java     target-price alert
│   │   │       ├── PriceReport.java    crowdsourced report lifecycle
│   │   │       ├── RefuelEstimator.java extra-travel break-even math
│   │   │       ├── FuelMath.java       Haversine, rounding, timestamps
│   │   │       ├── AuditEntry.java     audit record
│   │   │       └── FuelWiseManager.java all data + business rules
│   │   └── resources/                  .gitkeep (icons are drawn in code)
├── .vscode/
│   ├── launch.json                     Run FuelWise → fuelwise.Main
│   └── settings.json                   sourcePaths / outputPath
├── run.bat / run.sh
├── FuelWise.jar
├── .gitignore
└── README.md
```

The domain classes (`Fuel`, its subclasses, `GasStation`, `TripLog`,
`FuelWiseManager`, `VehicleProfile`, `PriceAlert`, `PriceReport`,
`RefuelEstimator`, `FuelMath`, `AuditEntry`) are unchanged from the OOP backend.
The Swing UI only reads and calls them, so encapsulation, inheritance,
polymorphism and abstraction remain intact for the OOP defense.

## Notes

- 14 sample Batangas City stations are seeded with the original names, prices,
  coordinates, hours, contacts and amenities; the default search radius is 10 km.
- Map tiles need an internet connection. They load in the background and are cached
  in memory; station markers, the radius ring, legend and markers still work offline.
- Map data: **Esri Dark Gray Canvas** and **OpenStreetMap contributors**. The
  attribution is shown in the bottom-right corner of the map.
- Data (accounts, trips, reports, alerts) is in memory for each run, like the React
  app's `localStorage` being reset.
- Money is displayed as `P58.50`, matching the React `formatPrice` helper.
- CO2 factors: gasoline 2.31, diesel 2.68, kerosene 2.52 kg/L; one tree absorbs
  21.77 kg CO2 per year.
- Price validation rules: values outside `P20–P200` are rejected, and deviations
  over ±15% from the current price are flagged for admin review.

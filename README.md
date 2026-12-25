<div align="center">

# FTC Team 32487 — Ctrl Z
### 2026–2027 *FIRST* Tech Challenge Season — **BIOBUZZ**

[![FTC SDK](https://shields.io)](https://github.com)
[![Motion Control](https://shields.io)](https://pedropathing.com)
[![Command Framework](https://shields.io)](#software-architecture)
[![FTCScout](https://shields.io)](https://ftcscout.org)

**Community Robotics Team | Houston, Texas | Mary Jackson League**

[FIRST FTC Events](https://firstinspires.org) • [FTCScout Profile](https://ftcscout.org) • <!-- TODO: Replace with your Instagram link, e.g.: [Instagram](https://instagram.com) --> [Instagram](#)

</div>

---

## Overview

Welcome to the official robot repository for **FTC Team 32487 (Ctrl Z)**. This codebase powers our competition robot for the **2026–2027 BIOBUZZ** season, combining Bezier trajectory following, command-based subsystem scheduling, and live browser telemetry.

---

## Competitive Track Record

### 2026–2027 Season — BIOBUZZ
- **Mary Jackson League — Meet 2:** Ranked **1st in Qualifications** (`4–1–0`), recording **46.11 npOPR** (Top ~18% worldwide) and **22.64 Auto npOPR** (Top ~8% worldwide).
- **Mary Jackson League — Meet 1:** Early-season baseline testing and autonomous trajectory validation.

### 2025–2026 Rookie Season — DECODE
- **Overall Record:** `18–6–0` across official competition matches (`16–4–0` Qualification, `2–2` Playoff).
- **Mary Jackson League Tournament:** Ranked 4th in Qualifications, competed as **Alliance 3 Captain**, finished as **Finalist Alliance Captain**, and earned the **Control Award**.
- **Texas – Houston Regional Championship:** Qualified and competed at the regional championship (17th of 36).

---

## Software Architecture

Our software stack is built on **FTC SDK v12.0** (Gradle 9.1 / AGP 8.13.2) and structured around deterministic motion and modular command scheduling:

| Layer | Technology | Purpose |
| :--- | :--- | :--- |
| **Trajectory & Localization** | **Pedro Pathing** | Continuous Bezier curve path following, velocity/heading profiling, and field-centric localization |
| **Command Scheduling** | **Ivy** | Command-based subsystem management (`Subsystems`, `Commands`, and non-blocking parallel/sequential autonomous routines) |
| **Live Tuning & Telemetry** | **Panels / FTC Dashboard** | Real-time `@Config` variable tuning, live field visualization, and telemetry graphing over Wi-Fi |
| **Rapid Deployment** | **Sloth (`deploySloth`)** | Incremental wireless `TeamCode` class pushing over ADB for rapid on-field iteration |

---

## Project Structure

<!-- TODO: Update the folder and file names below to match your actual packages inside TeamCode/src/main/java/org/firstinspires/ftc/teamcode/ -->

```text
TeamCode/src/main/java/org/firstinspires/ftc/teamcode/
├── constants/          # Drivetrain, odometry, and PIDF tuning constants
├── subsystems/         # Hardware abstractions (Drivetrain, Intake, Outtake, Vision, etc.)
├── commands/           # Reusable Ivy commands and multi-step mechanism sequences
├── opmodes/
│   ├── auto/           # BIOBUZZ autonomous OpModes built with Pedro Pathing + Ivy
│   └── teleop/         # Driver-controlled TeleOp OpModes and gamepad bindings
└── util/               # Helper utilities, sensor filters, and hardware wrappers

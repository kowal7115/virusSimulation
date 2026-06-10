# Virus Spread Simulation

A comprehensive, object-oriented Java simulation that models the spread of a pathogen across a grid-based world. This project was developed to demonstrate clean code principles, algorithmic simulation design, and robust unit testing.

---

## Key Features

- **Grid-Based World Model (`World` & `Region`):** Represents a 10x10 map where each region acts as an independent entity with unique population metrics (Healthy, Infected, Recovered, Dead).
- **Dynamic Transmission Factors:** Virus spreading speed and mortality rates adapt dynamically based on:
    - **Climate (`Climate`):** Environmental conditions affecting virus stability.
    - **Population Density:** Higher density increases the infection rate exponentially.
    - **Healthcare Level:** Better healthcare systems increase recovery rates and decrease mortality.
- **Advanced Transport Networks (`TransportType`):** Infection spreads naturally to adjacent regions (ground connection) or across long distances via **Air Travel (AIR)**.
- **Governmental Policy System (`PolicyStatus`):** Regions dynamically enforce counter-measures based on infection levels:
    - **Lockdown:** Significantly reduces local infection rates.
    - **Border Closures:** Mitigates risk from airborne transmission.
    - **Vaccination Programs:** Drastically accelerates population recovery and lowers infectivity.
- **Live Statistics & Console Dashboard (`Statistics`):** Visualizes the simulation turn-by-turn with a color-coded map and comprehensive metric reports.

---

##  Tech Stack & Architecture

- **Language:** Java 24
- **Build Tool:** Maven
- **Testing Framework:** JUnit 5 (Jupiter)
- **Design Patterns & Concepts:** Object-Oriented Programming (OOP), Separation of Concerns, Encapsulation, State Update Loops.

---

## Terminal Interface Legend

The simulation outputs a live 10x10 map grid using specific color indicators:

- 🔴 **Infected:** The region has an active outbreak (infected population > 0).
- 🟢 **Safe / Cleared:** No active infections. Either completely healthy or fully eradicated/immune population.
- ⚪ **Stabilized:** The region has more recovered/immune citizens than active infections.
- ⚫ **Crisis Level:** Severe outbreak leading to catastrophic loss (more than 40% of the total population deceased).

---

##  Unit Testing

Reliability and business logic constraints are fully verified via automated unit tests using **JUnit 5**. The test suite (`DiseaseTest`) focuses on state validation, probability-based mechanics, and boundary conditions within a single `Region`:

- **Outbreak Triggers & Safeguards:** Verifies that infection algorithms do not execute if there are zero initially infected hosts or if no active disease is assigned to the region.
- **Dynamic Spread Verification:** Ensures that under standard conditions, the pathogen successfully reproduces and expands the infected pool while reducing the healthy population.
- **Population Conservation Law:** Validates that during data updates (`updatePopulation`), the absolute total sum of the population (Healthy + Infected + Recovered + Dead) remains completely constant (no data leakage/ghost citizens).
- **Automated Policy Invocations:** Confirms that public safety thresholds work correctly—specifically testing if a severe outbreak automatically triggers emergency protocols like a **Lockdown**.

To execute the test suite from your terminal, run:
```bash
mvn test
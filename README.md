# Operating System Simulation System (CPCS361 - Operating Systems)

## Project Overview
This is an Operating System Simulation System implemented in Java.  

It simulates core OS functionalities including CPU Scheduling, Memory Management, and Device Allocation.  

The system handles job arrivals, manages resource constraints, and executes processes using Dynamic Round Robin (SR/AR) and Static Round Robin algorithms.

## Features
- Dynamic system configuration for Memory and Devices  
- Process Scheduling using Dynamic Round Robin (SR/AR)  
- Process Scheduling using Static Round Robin (10 + Team Number)  
- Resource Management (Memory allocation and Device reservation)  
- Priority-based Hold Queues (HQ1: Memory-sorted, HQ2: FIFO)  
- Calculation of Performance Metrics (Turnaround Time, Waiting Time)  
- Detailed System Status Snapshots  

## Files
- `SimulationController.java` – Main controller managing system clock, command parsing, and I/O  
- `PrManager.java` – Process Manager handling arrival routines, hold admissions, and CPU dispatching  
- `Process.java` – Represents a process/PCB with PID, burst time, memory requirements, and states  
- `OtherKerServices.java` – Manages system resources like RAM and peripheral devices  
- `Scheduler.java` – Interface defining the CPU scheduling contract  
- `DRoundRobinScheduler.java` – Implementation of the Dynamic RR using the SR/AR formula  
- `SRoundRobinScheduler.java` – Implementation of the Static RR with a fixed quantum  
- `Queue.java` – Custom implementation of generic and sorted queues  
- `input.txt` – Input file containing simulation commands  
- `output.txt` – Output file capturing system logs and results  

## Topics Covered
- CPU Scheduling Algorithms (Round Robin, Dynamic Quantum)  
- Memory Management and Allocation  
- Resource Management and Device Scheduling  
- Process State Transitions (Ready, Running, Hold, Finished)  
- Object-Oriented Programming (OOP)  
- File I/O (Scanner, PrintWriter)  
- Data Structures (Queues and Deques)  

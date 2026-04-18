Project Management System (JavaFX)
A robust Desktop Management Application built with Java and JavaFX, designed to streamline the workflow between administrators, project managers, and team members. This system provides a structured environment for task tracking, role-based access control, and real-time project monitoring.

🛠️ Tech Stack
Language: Java (JDK 17+)

GUI Framework: JavaFX

Data Persistence: Local File System (Java File I/O)

Architecture: MVC (Model-View-Controller) design pattern

🚀 Features
🔑 Admin Dashboard
The Admin acts as the system controller with full CRUD (Create, Read, Update, Delete) capabilities:

User Management: Add, edit, or remove Project Managers, Supervisors, and Team Members.

Security: Manage secure credentials (Email & Password) and assign specific roles.

Customization: Assign specific profile names and landing pages for each user.

👔 Project Manager Portal
Project Managers have the tools to oversee the entire lifecycle of any project:

Project Creation: Initialize new projects and define objectives.

Progress Tracking: Monitor completion percentages and overall project health.

Workload Oversight: Identify "who is doing what," track completed tasks, and view remaining milestones.

💻 Employee / Member Interface
Designed for focus and clarity for the technical staff:

Project Visibility: Access a list of assigned projects and their specific requirements.

Task Status: Update work progress and mark tasks as completed in real-time.

💾 Data Management
This project utilizes Java File Streams to manage data without the need for external database servers. The system handles:

Sequential data storage for users, roles, and project details.

Automatic initialization of data files upon the first run.

Data persistence across different sessions.

🚦 Getting Started
Prerequisites
Java Development Kit (JDK) 17 or higher.

JavaFX SDK.

Installation & Run
Clone the repository:

Bash
git clone https://github.com/your-username/your-repo-name.git
Open the project in your favorite IDE (IntelliJ, Eclipse, or NetBeans).

Configure JavaFX libraries in your project settings.

Run the Main.java file to launch the application.

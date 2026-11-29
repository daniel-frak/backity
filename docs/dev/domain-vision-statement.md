---
title: 'Domain Vision Statement'
order: 30
---

The domain model ensures reliable automation of the game preservation process
while allowing clear traceability between source files and their backups.

Specific game providers and storage solutions are abstracted away from the core and designed as supporting subdomains,
so that adding support for new ones is straightforward.

In addition to predefined game providers, custom ones can be added by the user, supporting manual file upload
so that all backups can be stored in the same place.

Each instance of a storage solution (e.g., several FTP connections) is accessed using a storage connection,
which holds the information needed to connect to it.

Multiple backup targets can be used simultaneously to ensure redundancy and can be added at any time by the user.
Each backup target uses one storage connection and has its own folder structure.
Several backup targets can share the same storage connection
(e.g., to replicate the files across several physical drives of the same remote computer).

Tracking mechanisms offer clear visibility into every file's status across all relevant backup targets,
making the backup process transparent at each stage.
"Integrity verified" is considered the final status for each file, in the context of a backup target.

Files are directly linked to their games while remaining accessible for independent browsing when needed.
Multiple versions of the same file can be stored at the same time
(such as installers for multiple versions of the same game).

Multiple users can use the same installation, each authenticating with game providers independently.
Backup targets can optionally be shared between them, in which case the file copies stored there are also shared.
A backup target is always owned by a single user, who decides whether to share it with others.
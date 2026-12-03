# Git Fundamentals & Collaboration — Explanation

This guide explains the core Git concepts demonstrated in the **Student Record Application** in simple terms, along with the actual commands used.

## 1. What Git Is
Git is a **distributed version control system** that tracks changes to files over time, lets you revisit earlier versions, and allows multiple developers to work safely on the same codebase.

## 2. What a Repository Is
A **repository** (repo) is a project folder tracked by Git (containing a hidden `.git/` directory that stores commit history, branches, and configuration).
- Command used: `git init -b main` (initializes a new Git repository starting on branch `main`).

## 3. What Commits Are
A **commit** is a permanent snapshot of your staged changes with a unique hash ID and a descriptive message.
- Commands used:
  - `git add .` (stages changes for the next snapshot)
  - `git commit -m "initial commit: student record application"` (saves the snapshot)
  - `git log --oneline` (views commit history)

## 4. What Branches Are
A **branch** is an independent line of development. Feature branches let you build or test new ideas without breaking the stable `main` branch.
- Command used: `git checkout -b feature/student-email` (creates and switches to a new branch).
- Branches created in this project: `main`, `feature/student-email`, `feature/update-readme`, `feature/update-description`.

## 5. What Merging Means
**Merging** combines the commit history of one branch into another (for example, bringing a completed feature into `main`).
- Commands used:
  - `git checkout main`
  - `git merge --no-ff feature/student-email -m "Merge branch 'feature/student-email'"`

## 6. What a Merge Conflict Is
A **merge conflict** happens when two branches modify the **same lines of the same file** (or one deletes a file the other modifies) and Git cannot automatically decide which version to keep.

## 7. How Merge Conflicts Are Resolved
1. Run `git status` to locate conflicted files.
2. Open the file and look for markers: `<<<<<<< HEAD` (current branch), `=======` (separator), and `>>>>>>> branch-name` (incoming branch).
3. Edit the file to keep the desired combined content and remove all marker lines.
4. Stage and commit the resolution:
   - `git add README.md`
   - `git commit -m "merge: resolve README description conflict from feature/update-description"`

## 8. What `.gitignore` Does
`.gitignore` tells Git which generated or local files (like `target/`, `*.class`, `*.log`, `.idea/`, `.vscode/`, `.DS_Store`) should **not** be tracked or committed, keeping the repository clean.

## 9. Difference Between Push and Pull
- **`git push -u origin main`**: Uploads your local commits to the remote repository (`origin`) so teammates can see them.
- **`git pull origin main`**: Downloads new commits from the remote repository (`origin`) and merges them into your local branch.

## 10. Why Remote Repositories Are Useful for Collaboration
Remote repositories on platforms like **GitHub** (`https://github.com/Naveen2113/HCL-TRAINING`) act as a shared central backup and collaboration hub where team members can push features, pull teammates' updates, review changes, and coordinate releases cleanly.

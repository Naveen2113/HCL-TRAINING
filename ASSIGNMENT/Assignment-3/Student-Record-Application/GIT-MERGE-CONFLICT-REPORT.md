# Git Merge Conflict Report

## 1. Branches Involved
- **`feature/update-readme`**
- **`feature/update-description`**
- Target branch: **`main`**

## 2. File Where the Conflict Occurred
- `README.md` (specifically the paragraph under `## Project Description`)

## 3. Why the Conflict Happened
Both `feature/update-readme` and `feature/update-description` were branched off the same base commit on `main`. Each branch modified the **exact same line** under `## Project Description` with different text:
1. `feature/update-readme` was merged into `main` first (`Merge branch 'feature/update-readme'`).
2. When `feature/update-description` was merged into `main` next, Git saw that the same line in `README.md` had changed in two different ways since the common ancestor, so Git paused the merge and marked a content conflict.

## 4. Conflicting Changes & Actual Git Output

Command executed:
```bash
git checkout main
git merge --no-ff feature/update-readme -m "Merge branch 'feature/update-readme'"
git merge feature/update-description
```

Actual Git output observed:
```text
Auto-merging README.md
CONFLICT (content): Merge conflict in README.md
Automatic merge failed; fix conflicts and then commit the result.
```

`git status` output during conflict:
```text
On branch main
You have unmerged paths.
  (fix conflicts and run "git commit")
  (use "git merge --abort" to abort the merge)

Unmerged paths:
  (use "git add <file>..." to mark resolution)
	both modified:   README.md
```

Actual conflict markers inside `README.md`:
```markdown
## Project Description
<<<<<<< HEAD
A beginner-friendly Java 17 console application that manages student records (ID, name, email, and marks) in an ArrayList with Maven build support.
=======
A lightweight CLI Student Record Manager built to demonstrate Git branching, merging, conflict resolution, and remote collaboration.
>>>>>>> feature/update-description
```

## 5. Steps Followed to Resolve the Conflict
1. Opened `README.md` and inspected the conflict markers (`<<<<<<< HEAD`, `=======`, `>>>>>>> feature/update-description`).
2. Combined both descriptions into a single clear sentence and removed all conflict markers.
3. Staged the resolved file:
   ```bash
   git add README.md
   ```
4. Completed the merge commit:
   ```bash
   git commit -m "merge: resolve README description conflict from feature/update-description"
   ```
5. Verified with `git status` (`nothing to commit, working tree clean`) and `git log --graph --oneline`.

## 6. Final Resolved Content
```markdown
## Project Description
A beginner-friendly, lightweight Java 17 CLI Student Record Manager that manages student records (ID, name, email, and marks) in an `ArrayList` with Maven build support—built to demonstrate Git branching, merging, conflict resolution, and remote collaboration.
```

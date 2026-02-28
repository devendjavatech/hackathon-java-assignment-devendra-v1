# Git Setup Instructions

This guide will help you add this project to a Git repository and push it to GitHub.

## Prerequisites

- Git installed on your machine
- GitHub account
- Repository created on GitHub

## Steps to Initialize and Push to GitHub

### 1. Initialize Git Repository

```bash
git init
```

### 2. Add All Files

```bash
git add .
```

### 3. Create Initial Commit

```bash
git commit -m "Initial commit: HCL Hackathon Java Assignment"
```

### 4. Add Remote Repository

Replace `YOUR_USERNAME` and `YOUR_REPO_NAME` with your actual GitHub username and repository name:

```bash
git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO_NAME.git
```

Or if using SSH:

```bash
git remote add origin git@github.com:YOUR_USERNAME/YOUR_REPO_NAME.git
```

### 5. Create and Switch to Main Branch

```bash
git branch -M main
```

### 6. Push to GitHub

```bash
git push -u origin main
```

## CI/CD Pipeline

This project includes GitHub Actions workflows:

- **maven-ci.yml**: Runs on every push/PR to build and test the application
- **docker-build.yml**: Builds and pushes Docker images
- **code-quality.yml**: Performs code quality checks

The pipelines will automatically run when you push to GitHub.

## Docker Support

Build and run with Docker:

```bash
# Build Docker image
docker build -t hackathon-app .

# Run with Docker Compose
docker-compose up -d
```

## Useful Git Commands

```bash
# Check status
git status

# Create a new branch
git checkout -b feature/your-feature

# Add specific files
git add file1.java file2.java

# Commit changes
git commit -m "Your commit message"

# Push changes
git push origin branch-name

# Pull latest changes
git pull origin main

# View commit history
git log --oneline

# View remote repositories
git remote -v
```

## Branching Strategy

- `main`: Production-ready code
- `develop`: Development branch
- `feature/*`: Feature branches
- `bugfix/*`: Bug fix branches
- `hotfix/*`: Hotfix branches

## Need Help?

If you encounter issues:
1. Check that Git is installed: `git --version`
2. Verify your remote URL: `git remote -v`
3. Ensure you have proper permissions on the GitHub repository
4. Check GitHub Actions tab for pipeline status

For more information, see [CONTRIBUTING.md](CONTRIBUTING.md)


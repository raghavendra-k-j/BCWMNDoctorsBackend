### Command to Create Required Folders
Run it inside the Modules folder
```powershell
foreach ($dir in "dto", "entity", "repository", "service", "controllers") {
    New-Item -ItemType Directory -Force -Name $dir
}
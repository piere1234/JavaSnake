## Getting Started

Welcome to the VS Code Java world. Here is a guideline to help you get started to write Java code in Visual Studio Code.

## Folder Structure

The workspace contains two folders by default, where:

- `src`: the folder to maintain sources
- `lib`: the folder to maintain dependencies

Meanwhile, the compiled output files will be generated in the `bin` folder by default.

> If you want to customize the folder structure, open `.vscode/settings.json` and update the related settings there.

## Dependency Management

The `JAVA PROJECTS` view allows you to manage your dependencies. More details can be found [here](https://github.com/microsoft/vscode-java-dependency#manage-dependencies).

## Assets

Place game assets under the `assets` folder:

- `assets/images`: image files used by the game.
  - Required: `head.png`, `body.png`, `corner.png`, `tail.png`
  - Optional: `apple.png` (renders the apple instead of a red circle)

- `assets/sounds`: sound files (reserved for future use).

Notes:
- The game uses only your images; no auto-generated sprites or GIF fallbacks.
- All images must be placed under `assets/images` using the exact filenames above.

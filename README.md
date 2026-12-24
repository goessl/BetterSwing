# BetterSwing

Small extensions for Java Swing, for Java 8 and later.

| Package       | Content                                            |
| ------------- | -------------------------------------------------- |
| `blobs`       | Immutable byte containers                          |
| `collections` | Lists, sets, maps and tables that are Swing models |
| `editor`      | Dialogs to create, edit and view values            |
| `images`      | Image and icon panels                              |
| `indicators`  | Text overlays for components, e.g. `<null>`        |
| `localdate`   | Input fields for `LocalDate`                       |
| `text`        | Nullable text fields                               |
| `wizards`     | Login and sign up panels                           |

## Build

Open the project in NetBeans and build it, this creates `dist/BetterSwing.jar`.
Only `blobs` needs a library: Apache Commons IO, included in `lib`.

## License

[MIT](LICENSE)

The libraries in `lib` have their own license: Apache Commons IO and NetBeans
CopyLibs (Apache License 2.0).

`AdvancedImagePanel` was written by Claude (Anthropic).

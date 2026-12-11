# Cat Care public site

English and Brazilian Portuguese pages for https://wastingnotime.org/cat-care/.
The site introduces the offline Android app and links to Google Play. The
English and Portuguese privacy pages reflect [the app policy](../../docs/privacy-policy.md).

From the repository root, run `npm ci` and `npm run build`. Run
`npx cf dev` and open `/cat-care/` for a local preview. CI builds site changes
and provides manual deployment from main using the `CLOUDFLARE_API_TOKEN`
repository secret. The Worker serves the Cat Care path and its descendants.

Each language has its own narrated MP4, WebP poster, and WebVTT captions.
The walkthroughs use Cat Care screenshots with example data and native video
controls. Update the video, poster, and captions together when the app flow changes.

On the initial deployment, the upload succeeded but the CLI returned Cloudflare
error 10007 while applying triggers. Running `npx cf workers triggers deploy`
after the upload registered the two Cat Care routes.

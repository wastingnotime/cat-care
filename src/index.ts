const sitePrefix = '/cat-care';
const walkthroughVideo = /^\/assets\/walkthrough-(en|pt-br)\.mp4$/;

async function serveWalkthrough(request: Request, response: Response): Promise<Response> {
  const headers = new Headers(response.headers);
  headers.set('Accept-Ranges', 'bytes');
  const range = request.headers.get('Range')?.match(/^bytes=(\d*)-(\d*)$/i);
  const ifRange = request.headers.get('If-Range');
  const stale = ifRange && (ifRange.startsWith('W/')
    || (ifRange !== headers.get('ETag') && ifRange !== headers.get('Last-Modified')));
  if (request.method !== 'GET' || !range || (!range[1] && !range[2]) || stale) {
    return new Response(response.body, { status: response.status, headers });
  }

  // Workers Static Assets serves the complete file even for a range request.
  const video = new Uint8Array(await response.arrayBuffer());
  const length = video.byteLength;
  const start = range[1] ? Number(range[1]) : Math.max(0, length - Number(range[2]));
  const end = range[1] && range[2] ? Math.min(length - 1, Number(range[2])) : length - 1;
  if (start > end) {
    headers.set('Content-Range', `bytes */${length}`);
    headers.set('Content-Length', '0');
    return new Response(null, { status: 416, headers });
  }
  headers.set('Content-Range', `bytes ${start}-${end}/${length}`);
  headers.set('Content-Length', String(end - start + 1));
  return new Response(video.subarray(start, end + 1), { status: 206, headers });
}

export default {
  async fetch(request: Request, env: { ASSETS: { fetch(request: Request): Promise<Response> } }): Promise<Response> {
    const url = new URL(request.url);
    if (url.pathname !== sitePrefix && !url.pathname.startsWith(`${sitePrefix}/`)) {
      return new Response('Not Found', { status: 404 });
    }
    if (url.pathname === sitePrefix) {
      url.pathname += '/';
      return Response.redirect(url.toString(), 308);
    }
    url.pathname = url.pathname.slice(sitePrefix.length);
    const isWalkthrough = walkthroughVideo.test(url.pathname);
    const assetRequest = new Request(url, request);
    if (isWalkthrough) {
      assetRequest.headers.delete('Range');
      assetRequest.headers.delete('If-Range');
    }
    const response = await env.ASSETS.fetch(assetRequest);
    if (response.status === 200 && isWalkthrough) {
      return serveWalkthrough(request, response);
    }
    // Asset canonicalization redirects must retain the public route prefix.
    const location = response.headers.get('Location');
    if (response.status >= 300 && response.status < 400 && location) {
      const target = new URL(location, url);
      if (target.origin === url.origin && !target.pathname.startsWith(`${sitePrefix}/`)) {
        target.pathname = sitePrefix + target.pathname;
        return Response.redirect(target.toString(), response.status);
      }
    }
    return response;
  },
};

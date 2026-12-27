// MS Dairy frontend configuration.
// Local development: the backend runs at http://localhost:8080.
// Production: set your deployed backend URL (Render) in PROD_API_BASE below.
(function () {
  var PROD_API_BASE = "https://ms-dairy-api.onrender.com";
  var isLocal = location.hostname === "localhost" || location.hostname === "127.0.0.1" || location.protocol === "file:";
  window.MS_DAIRY_API_BASE = isLocal ? "http://localhost:8080" : PROD_API_BASE;
})();

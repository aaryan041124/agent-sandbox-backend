import json
import threading
import unittest
import urllib.error
import urllib.request
from datetime import datetime, timedelta, timezone

from server import make_server


class TimeEndpointTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.httpd = make_server("127.0.0.1", 0)  # port 0: pick a free port
        cls.base = f"http://127.0.0.1:{cls.httpd.server_address[1]}"
        cls.thread = threading.Thread(target=cls.httpd.serve_forever, daemon=True)
        cls.thread.start()

    @classmethod
    def tearDownClass(cls):
        cls.httpd.shutdown()
        cls.httpd.server_close()

    def test_api_time(self):
        with urllib.request.urlopen(self.base + "/api/time") as resp:
            self.assertEqual(resp.status, 200)
            self.assertEqual(resp.headers["Content-Type"], "application/json")
            self.assertIn("Access-Control-Allow-Origin", resp.headers)
            data = json.loads(resp.read())
        parsed = datetime.fromisoformat(data["iso"].replace("Z", "+00:00"))
        self.assertEqual(parsed.utcoffset(), timedelta(0))
        delta = abs(datetime.now(timezone.utc) - parsed)
        self.assertLess(delta, timedelta(seconds=5))

    def test_unknown_path_404(self):
        with self.assertRaises(urllib.error.HTTPError) as ctx:
            urllib.request.urlopen(self.base + "/nope")
        self.assertEqual(ctx.exception.code, 404)


if __name__ == "__main__":
    unittest.main()

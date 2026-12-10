import json
import threading
import unittest
import urllib.error
import urllib.request

from server import make_server


class GreetingTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.srv = make_server(0)
        cls.port = cls.srv.server_address[1]
        threading.Thread(target=cls.srv.serve_forever, daemon=True).start()

    @classmethod
    def tearDownClass(cls):
        cls.srv.shutdown()
        cls.srv.server_close()

    def test_greeting(self):
        with urllib.request.urlopen(f"http://127.0.0.1:{self.port}/api/greeting") as r:
            self.assertEqual(r.status, 200)
            self.assertEqual(json.load(r), {"message": "Hello from the backend!"})

    def test_not_found(self):
        with self.assertRaises(urllib.error.HTTPError) as c:
            urllib.request.urlopen(f"http://127.0.0.1:{self.port}/nope")
        self.assertEqual(c.exception.code, 404)


if __name__ == "__main__":
    unittest.main()

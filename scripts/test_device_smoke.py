import unittest
import xml.etree.ElementTree as ET
from unittest import mock

import device_smoke

READER_XML = """<hierarchy rotation="0">
  <node text="" content-desc="" package="com.android.systemui" bounds="[0,0][1080,2424]" />
  <node text="ఆదికాండము" content-desc="" package="com.maharshi.mannabible" bounds="[0,100][1080,200]" />
  <node text="" content-desc="పుస్తకాలు మరియు అధ్యాయాలను ఎంచుకోవడానికి తెరవండి"
        package="com.maharshi.mannabible" bounds="[900,100][1040,240]" />
  <node text="" content-desc="1 ఆదికాండము" package="com.maharshi.mannabible" bounds="[0,300][1080,500]" />
  <node text="చదవండి" content-desc="" package="com.maharshi.mannabible" bounds="[0,2200][360,2400]" />
  <node text="హైలెట్లు" content-desc="" package="com.maharshi.mannabible" bounds="[360,2200][720,2400]" />
  <node text="సెట్టింగులు" content-desc="" package="com.maharshi.mannabible" bounds="[720,2200][1080,2400]" />
</hierarchy>"""


class DeviceSmokeTest(unittest.TestCase):
    def test_parse_center(self):
        self.assertEqual(device_smoke.parse_center("[0,100][1080,200]"), (540, 150))
        self.assertIsNone(device_smoke.parse_center("invalid"))

    def test_reader_screen_detection(self):
        root = ET.fromstring(READER_XML)
        self.assertTrue(device_smoke.is_reader_screen(root))
        other_package = ET.fromstring(
            READER_XML.replace("com.maharshi.mannabible", "com.example")
        )
        self.assertFalse(device_smoke.is_reader_screen(other_package))

    def test_wait_for_center_finds_node(self):
        root = ET.fromstring(READER_XML)
        with mock.patch.object(device_smoke, "dump_ui", return_value=root):
            center = device_smoke.wait_for_center(None, "text", "సెట్టింగులు", 0.1, 0)
        self.assertEqual(center, (900, 2300))

    def test_tap_sends_center_to_adb(self):
        root = ET.fromstring(READER_XML)
        with (
            mock.patch.object(device_smoke, "dump_ui", return_value=root),
            mock.patch.object(device_smoke, "run_adb") as run_adb,
        ):
            device_smoke.tap("%s", "text", "సెట్టింగులు", 0.1, 0)
        run_adb.assert_called_once_with(
            "%s", "shell", "input", "tap", "900", "2300"
        )

    def test_assert_reader_passes_on_reader_screen(self):
        root = ET.fromstring(READER_XML)
        with (
            mock.patch.object(device_smoke, "dump_ui", return_value=root),
            mock.patch("builtins.print") as printed,
        ):
            device_smoke.assert_reader(None, 0.1)
        printed.assert_called_once_with("Reader screen OK")


if __name__ == "__main__":
    unittest.main()

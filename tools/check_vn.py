"""Check the bundled data and optionally verify a built APK. Run with Python 3."""
from pathlib import Path
import sqlite3
import sys
import zipfile

asset = Path(__file__).resolve().parents[1] / "app/src/main/assets/vn.sqlite"
with sqlite3.connect(asset.as_uri() + "?mode=ro", uri=True) as db:
    assert db.execute("PRAGMA integrity_check").fetchone() == ("ok",)
    assert db.execute("SELECT version FROM version").fetchone() == ("202612",)
    n, distinct = db.execute("""
        SELECT COUNT(*), COUNT(DISTINCT id)
        FROM speed_data JOIN speed_index USING(id)
        WHERE speed > 0 AND length(polyline)>0
          AND minLat <= maxLat AND minLon <= maxLon
    """).fetchone()
    assert n == distinct == 42363, (n, distinct)
    # Snapshot fixtures only. These are not surveyed limits.
    for way, speed in [(9656730, 50), (9965723, 60), (253348400, 120)]:
        assert db.execute("SELECT speed FROM speed_data WHERE id=?", (way,)).fetchone() == (speed,)
    print(f"Validated {n} speed records")
if len(sys.argv) > 1:
    with zipfile.ZipFile(sys.argv[1]) as apk:
        assert apk.read("assets/vn.sqlite") == asset.read_bytes()
        print("APK contains the verified Vietnam database")

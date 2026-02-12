@echo off
echo ========================================
echo Testing Metadata Snapshot API
echo ========================================
echo.

echo 1. Getting recent snapshots...
curl -X GET "http://localhost:8080/api/snapshots?limit=10"
echo.
echo.

echo 2. Getting snapshots by table name (user)...
curl -X GET "http://localhost:8080/api/snapshots/table/user"
echo.
echo.

echo ========================================
echo Test completed!
echo ========================================
pause

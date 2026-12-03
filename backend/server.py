
from flask import Flask, request, jsonify
import sqlite3
import json

app = Flask(__name__)

DATABASE = "server_issues.db"


def connect():
    return sqlite3.connect(DATABASE)


def initialize_database():
    with connect() as db:
        db.execute("""
            CREATE TABLE IF NOT EXISTS issues (
                id TEXT PRIMARY KEY,
                data TEXT NOT NULL
            )
        """)


def get_issue(db, issue_id):

    row = db.execute(
        "SELECT data FROM issues WHERE id = ?",
        (issue_id,)
    ).fetchone()

    return json.loads(row[0]) if row else None


def save_issue(db, issue):

    db.execute("""
        INSERT OR REPLACE INTO issues (id, data)
        VALUES (?, ?)
    """, (
        issue["id"],
        json.dumps(issue)
    ))


@app.route("/")
def home():
    return jsonify({
        "application": "Bug Tracker API",
        "status": "Running"
    })


@app.route("/issues", methods=["GET"])
def get_issues():

    with connect() as db:

        rows = db.execute(
            "SELECT data FROM issues"
        ).fetchall()

        return jsonify([
            json.loads(row[0]) for row in rows
        ])


@app.route("/issues", methods=["POST"])
def create_issue():

    payload = request.get_json()

    issue_id = payload["id"]

    with connect() as db:

        db.execute("BEGIN IMMEDIATE")

        existing = get_issue(db, issue_id)

        if existing:

            return jsonify(existing), 200

        issue = {
            "id": issue_id,
            "title": payload["title"],
            "description": payload["description"],
            "priority": payload["priority"],
            "status": payload["status"],
            "createdAt": payload["createdAt"],
            "deleted": False,
            "revision": 1
        }

        save_issue(db, issue)

    return jsonify(issue), 201


@app.route("/issues/<issue_id>", methods=["PUT"])
def update_issue(issue_id):

    payload = request.get_json()

    with connect() as db:

        db.execute("BEGIN IMMEDIATE")

        issue = get_issue(db, issue_id)

        if not issue or issue["deleted"]:

            return jsonify({
                "error": "Issue not found"
            }), 404

        if payload.get("expectedRevision") != issue["revision"]:

            return jsonify({
                "error": "Revision conflict"
            }), 409

        issue["title"] = payload["title"]
        issue["description"] = payload["description"]
        issue["priority"] = payload["priority"]
        issue["status"] = payload["status"]

        issue["revision"] += 1

        save_issue(db, issue)

    return jsonify(issue)


@app.route("/issues/<issue_id>", methods=["DELETE"])
def delete_issue(issue_id):

    expected = request.args.get(
        "expectedRevision",
        type=int
    )

    with connect() as db:

        db.execute("BEGIN IMMEDIATE")

        issue = get_issue(db, issue_id)

        if issue is None:

            issue = {
                "id": issue_id,
                "title": "",
                "description": "",
                "priority": "",
                "status": "",
                "createdAt": 0,
                "deleted": True,
                "revision": 1
            }

        else:

            if issue["deleted"]:
                return jsonify(issue)

            if expected != issue["revision"]:

                return jsonify({
                    "error": "Revision conflict"
                }), 409

            issue["deleted"] = True
            issue["revision"] += 1

        save_issue(db, issue)

    return jsonify(issue)


if __name__ == "__main__":

    initialize_database()

    app.run(
        host="127.0.0.1",
        port=5000
    )

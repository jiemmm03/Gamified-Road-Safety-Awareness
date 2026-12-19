#!/usr/bin/env node
// Adds or removes an ID reviewer (admins/{uid}). Only the project owner runs this, from a trusted
// computer, with a service-account key or `gcloud auth application-default login`.
//
//   node tools/admin-setup/grant-reviewer.mjs list    --project <id>
//   node tools/admin-setup/grant-reviewer.mjs grant   --project <id> --uid <uid> --username <name> --role admin|super_admin
//   node tools/admin-setup/grant-reviewer.mjs revoke  --project <id> --uid <uid>
//
// Why both --uid and --username: a Firebase login for a username can be created by whoever signs in
// with it first. Take the UID from the reviewer's own phone (the "Not authorized" card on the ID
// Verification screen shows it) and the script checks that this UID really belongs to that username.
// firebase-admin is loaded from functions/node_modules (run `npm ci` in functions/ first).

import { createRequire } from 'node:module';
import { fileURLToPath } from 'node:url';
import path from 'node:path';

const here = path.dirname(fileURLToPath(import.meta.url));
const require = createRequire(path.join(here, '..', '..', 'functions', 'package.json'));
const { initializeApp, applicationDefault } = require('firebase-admin/app');
const { getAuth } = require('firebase-admin/auth');
const { getFirestore, FieldValue } = require('firebase-admin/firestore');

const EMAIL_DOMAIN = 'learners.gamifiedroadsafetyawareness.firebaseapp.com';

function args() {
  const [command, ...rest] = process.argv.slice(2);
  const opts = {};
  for (let i = 0; i < rest.length; i += 2) {
    if (!rest[i].startsWith('--')) throw new Error(`Unexpected argument: ${rest[i]}`);
    opts[rest[i].slice(2)] = rest[i + 1];
  }
  return { command, opts };
}

function fail(message) {
  console.error(`Error: ${message}`);
  process.exit(1);
}

const { command, opts } = args();
if (!['list', 'grant', 'revoke'].includes(command)) fail('Command must be list, grant or revoke.');
if (!opts.project) fail('--project <firebase-project-id> is required.');

initializeApp({ credential: applicationDefault(), projectId: opts.project });
const db = getFirestore();
const auth = getAuth();

if (command === 'list') {
  const snap = await db.collection('admins').get();
  if (snap.empty) console.log('No reviewers yet.');
  for (const doc of snap.docs) {
    const d = doc.data();
    console.log(`${doc.id}  ${d.username ?? '?'}  ${d.role}  ${d.active === false ? 'INACTIVE' : 'active'}`);
  }
  process.exit(0);
}

if (!opts.uid) fail('--uid is required.');
const user = await auth.getUser(opts.uid).catch(() => fail(`No Firebase login with UID ${opts.uid}.`));

if (command === 'revoke') {
  await db.doc(`admins/${opts.uid}`).set(
    { active: false, revokedAt: FieldValue.serverTimestamp() },
    { merge: true }
  );
  console.log(`Reviewer access removed for ${user.email}. Their past decisions stay in the audit trail.`);
  process.exit(0);
}

// grant
if (!['admin', 'super_admin'].includes(opts.role)) fail('--role must be admin or super_admin.');
const username = (opts.username ?? '').trim().toLowerCase();
if (!username) fail('--username is required.');
if (user.email !== `${username}@${EMAIL_DOMAIN}`) {
  fail(`UID ${opts.uid} belongs to ${user.email}, not to "${username}". Nothing was changed.`);
}
if (user.disabled) fail('That login is disabled.');

await db.doc(`admins/${opts.uid}`).set({
  username,
  role: opts.role,
  active: true,
  grantedAt: FieldValue.serverTimestamp()
});
console.log(`${username} (${opts.uid}) can now review IDs as ${opts.role}.`);

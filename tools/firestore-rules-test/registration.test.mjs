// Checks firestore.rules against registration requests sent straight to Firestore, bypassing the app.
// Run from this folder:  npm install  then  npm test   (starts the local emulator; nothing touches production)
import { readFileSync } from 'node:fs';
import { after, before, beforeEach, describe, test } from 'node:test';
import {
  assertFails,
  assertSucceeds,
  initializeTestEnvironment,
} from '@firebase/rules-unit-testing';
import { deleteDoc, doc, setDoc, updateDoc } from 'firebase/firestore';

let env;
let db;

// Philippine date (UTC+8), shifted by whole years/days, as yyyy-MM-dd.
function phDate({ years = 0, days = 0 } = {}) {
  const now = new Date(Date.now() + 8 * 3600 * 1000);
  const d = new Date(Date.UTC(now.getUTCFullYear() - years, now.getUTCMonth(), now.getUTCDate()));
  d.setUTCDate(d.getUTCDate() + days);
  return d.toISOString().slice(0, 10);
}

function learner(overrides = {}) {
  return {
    username: 'juan_16',
    firstName: 'Juan',
    middleName: null,
    lastName: 'Dela Cruz',
    displayName: 'Juan Dela Cruz',
    dateOfBirth: phDate({ years: 20 }),
    role: 'user',
    gender: '',
    contactNumber: '',
    registrationSource: 'self_signup',
    isActive: true,
    isOnline: false,
    ...overrides,
  };
}

before(async () => {
  env = await initializeTestEnvironment({
    projectId: 'demo-roadsafe-rules',
    firestore: { rules: readFileSync('../../firestore.rules', 'utf8') },
  });
});

beforeEach(async () => {
  await env.clearFirestore();
  db = env.unauthenticatedContext().firestore();
});

after(async () => {
  await env?.cleanup();
});

describe('new registrations', () => {
  test('accepts a learner who turns 16 today', async () => {
    await assertSucceeds(setDoc(doc(db, 'users/juan_16'), learner({ dateOfBirth: phDate({ years: 16 }) })));
  });

  test('accepts a learner older than 16', async () => {
    await assertSucceeds(setDoc(doc(db, 'users/juan_16'), learner({ dateOfBirth: phDate({ years: 45 }) })));
  });

  test('rejects a learner who turns 16 tomorrow', async () => {
    await assertFails(setDoc(doc(db, 'users/juan_16'), learner({ dateOfBirth: phDate({ years: 16, days: 1 }) })));
  });

  test('rejects a 10-year-old', async () => {
    await assertFails(setDoc(doc(db, 'users/juan_16'), learner({ dateOfBirth: phDate({ years: 10 }) })));
  });

  test('rejects a date of birth in the future', async () => {
    await assertFails(setDoc(doc(db, 'users/juan_16'), learner({ dateOfBirth: phDate({ days: 3 }) })));
  });

  test('rejects an impossible date (30 February)', async () => {
    await assertFails(setDoc(doc(db, 'users/juan_16'), learner({ dateOfBirth: '2000-02-30' })));
  });

  test('accepts 29 February in a leap year', async () => {
    await assertSucceeds(setDoc(doc(db, 'users/juan_16'), learner({ dateOfBirth: '2000-02-29' })));
  });

  test('rejects a badly formatted date', async () => {
    await assertFails(setDoc(doc(db, 'users/juan_16'), learner({ dateOfBirth: '01/02/2000' })));
  });

  test('rejects an age above 120', async () => {
    await assertFails(setDoc(doc(db, 'users/juan_16'), learner({ dateOfBirth: '1900-01-01' })));
  });

  test('accepts a middle name, a null one, or none at all', async () => {
    await assertSucceeds(setDoc(doc(db, 'users/a_user'), learner({ username: 'a_user', middleName: 'Ma. Luisa' })));
    await assertSucceeds(setDoc(doc(db, 'users/b_user'), learner({ username: 'b_user', middleName: null })));
    const { middleName, ...noMiddle } = learner({ username: 'c_user' });
    await assertSucceeds(setDoc(doc(db, 'users/c_user'), noMiddle));
  });

  test('accepts names with Ñ, apostrophes, hyphens and periods', async () => {
    await assertSucceeds(setDoc(doc(db, 'users/juan_16'),
      learner({ firstName: 'Niño', lastName: "O'Neil-Ñañez Jr." })));
  });

  test('rejects a missing first name', async () => {
    const { firstName, ...data } = learner();
    await assertFails(setDoc(doc(db, 'users/juan_16'), data));
  });

  test('rejects a missing last name', async () => {
    const { lastName, ...data } = learner();
    await assertFails(setDoc(doc(db, 'users/juan_16'), data));
  });

  test('rejects an empty first name', async () => {
    await assertFails(setDoc(doc(db, 'users/juan_16'), learner({ firstName: '' })));
  });

  test('rejects numbers and symbols in names', async () => {
    await assertFails(setDoc(doc(db, 'users/juan_16'), learner({ firstName: 'Juan2' })));
    await assertFails(setDoc(doc(db, 'users/juan_16'), learner({ lastName: '<script>' })));
    await assertFails(setDoc(doc(db, 'users/juan_16'), learner({ middleName: 'B@d' })));
  });

  test('rejects untrimmed names and double spaces', async () => {
    await assertFails(setDoc(doc(db, 'users/juan_16'), learner({ firstName: ' Juan' })));
    await assertFails(setDoc(doc(db, 'users/juan_16'), learner({ lastName: 'Dela  Cruz' })));
  });

  test('rejects a name longer than 50 characters', async () => {
    await assertFails(setDoc(doc(db, 'users/juan_16'), learner({ lastName: 'A'.repeat(51) })));
  });

  test('rejects a self-registration that claims an admin role', async () => {
    await assertFails(setDoc(doc(db, 'users/juan_16'), learner({ role: 'admin' })));
    await assertFails(setDoc(doc(db, 'users/juan_16'), learner({ role: 'super_admin' })));
  });

  test('rejects a self-registration that stores a password', async () => {
    await assertFails(setDoc(doc(db, 'users/juan_16'), learner({ password: 'secret123' })));
  });

  test('rejects a username that does not match the document id', async () => {
    await assertFails(setDoc(doc(db, 'users/juan_16'), learner({ username: 'someone_else' })));
  });

  test('rejects invalid usernames', async () => {
    await assertFails(setDoc(doc(db, 'users/Juan_16'), learner({ username: 'Juan_16' })));
    await assertFails(setDoc(doc(db, 'users/ab'), learner({ username: 'ab' })));
    await assertFails(setDoc(doc(db, 'users/juan-16'), learner({ username: 'juan-16' })));
  });
});

describe('existing profiles', () => {
  test('a default or admin-created profile without registration fields is still accepted', async () => {
    await assertSucceeds(setDoc(doc(db, 'users/officer1'),
      { username: 'officer1', displayName: 'Officer', role: 'admin', age: 30, isActive: true }));
  });

  test('presence updates after login still work', async () => {
    await env.withSecurityRulesDisabled(async (ctx) => {
      await setDoc(doc(ctx.firestore(), 'users/juan_16'), learner());
    });
    await assertSucceeds(setDoc(doc(db, 'users/juan_16'),
      { username: 'juan_16', isOnline: true, lastLoginAt: Date.now() }, { merge: true }));
  });

  test('changing a learner\'s date of birth to under 16 is rejected', async () => {
    await env.withSecurityRulesDisabled(async (ctx) => {
      await setDoc(doc(ctx.firestore(), 'users/juan_16'), learner());
    });
    await assertFails(updateDoc(doc(db, 'users/juan_16'), { dateOfBirth: phDate({ years: 12 }) }));
  });

  test('adding an under-16 date of birth to an old profile is rejected', async () => {
    await env.withSecurityRulesDisabled(async (ctx) => {
      await setDoc(doc(ctx.firestore(), 'users/legacy'), { username: 'legacy', displayName: 'Old', role: 'user' });
    });
    await assertFails(updateDoc(doc(db, 'users/legacy'),
      { firstName: 'Old', lastName: 'User', dateOfBirth: phDate({ years: 14 }) }));
  });

  test('a valid name change is accepted', async () => {
    await env.withSecurityRulesDisabled(async (ctx) => {
      await setDoc(doc(ctx.firestore(), 'users/juan_16'), learner());
    });
    await assertSucceeds(updateDoc(doc(db, 'users/juan_16'), { lastName: 'Santos' }));
  });

  test('admins can still delete a profile', async () => {
    await env.withSecurityRulesDisabled(async (ctx) => {
      await setDoc(doc(ctx.firestore(), 'users/juan_16'), learner());
    });
    await assertSucceeds(deleteDoc(doc(db, 'users/juan_16')));
  });

  test('other collections are unchanged (login timeline still writable)', async () => {
    await assertSucceeds(setDoc(doc(db, 'user_logins/e1'), { username: 'juan_16', status: 'SUCCESS' }));
  });
});

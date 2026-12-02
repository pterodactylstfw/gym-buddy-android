// Run: cd firestore-tests && npm install && npm test   (needs Java for the Firestore emulator)
import { initializeTestEnvironment, assertSucceeds as ok, assertFails as no } from '@firebase/rules-unit-testing';
import { readFileSync } from 'fs';
import { doc, getDoc, setDoc, updateDoc, deleteDoc, collection, query, where, getDocs, deleteField, arrayUnion } from 'firebase/firestore';
const env = await initializeTestEnvironment({ projectId: 'demo-gb', firestore: { rules: readFileSync('../firestore.rules', 'utf8'), host: '127.0.0.1', port: 8080 } });
const A = env.authenticatedContext('alice').firestore(), B = env.authenticatedContext('bob').firestore(), anon = env.unauthenticatedContext().firestore();
let n = 0; const t = async (name, p) => { await p; n++; console.log('ok', name); };
// legacy doc seeded with private fields
await env.withSecurityRulesDisabled(async c => { await setDoc(doc(c.firestore(), 'users/alice'), { userId: 'alice', username: 'alice', name: 'A', avatarUri: '', friends: [], email: 'a@x', weight: 80 }); });
await t('migrate legacy to private', ok(setDoc(doc(A, 'users/alice/private/profile'), { email: 'a@x', weight: 80 }, { merge: true })));
await t('strip legacy fields', ok(updateDoc(doc(A, 'users/alice'), { email: deleteField(), weight: deleteField() })));
await t('bob registers', ok(setDoc(doc(B, 'users/bob'), { userId: 'bob', username: 'bob', name: 'B', avatarUri: '' }, { merge: true })));
await t('bob private email', ok(setDoc(doc(B, 'users/bob/private/profile'), { email: 'b@x' }, { merge: true })));
await t('cannot put email public', no(updateDoc(doc(B, 'users/bob'), { email: 'b@x' })));
await t('alice reads bob public', ok(getDoc(doc(A, 'users/bob'))));
await t('alice cannot read bob private', no(getDoc(doc(A, 'users/bob/private/profile'))));
await t('anon cannot read users', no(getDoc(doc(anon, 'users/bob'))));
await t('search by username', ok(getDocs(query(collection(A, 'users'), where('username', '>=', 'b')))));
await t('alice follows bob', ok(updateDoc(doc(A, 'users/alice'), { friends: ['bob'] })));
await t('bob cannot edit alice name', no(updateDoc(doc(B, 'users/alice'), { name: 'hacked' })));
await t('bob cannot add to alice friends', no(updateDoc(doc(B, 'users/alice'), { friends: ['bob', 'eve'] })));
await t('follow notification', ok(setDoc(doc(A, 'users/bob/notifications/n1'), { senderUserId: 'alice', recipientUserId: 'bob', type: 'FOLLOW', read: false })));
await t('spoofed notification', no(setDoc(doc(A, 'users/bob/notifications/n2'), { senderUserId: 'eve', recipientUserId: 'bob' })));
await t('alice cannot read bob notifications', no(getDoc(doc(A, 'users/bob/notifications/n1'))));
await t('bob marks read', ok(updateDoc(doc(B, 'users/bob/notifications/n1'), { read: true })));
await t('bob posts', ok(setDoc(doc(B, 'posts/p1'), { postId: 'p1', userId: 'bob', claps: 0, clappedBy: [], comments: 0, workoutName: 'Legs' })));
await t('alice cannot post as bob', no(setDoc(doc(A, 'posts/p2'), { userId: 'bob' })));
await t('alice claps', ok(updateDoc(doc(A, 'posts/p1'), { claps: 1, clappedBy: ['alice'] })));
await t('alice cannot rename post', no(updateDoc(doc(A, 'posts/p1'), { workoutName: 'x' })));
await t('alice comments', ok(setDoc(doc(A, 'posts/p1/comments/c1'), { userId: 'alice', text: 'nice' })));
await t('comment counter', ok(updateDoc(doc(A, 'posts/p1'), { comments: 1 })));
await t('alice cannot delete bob post', no(deleteDoc(doc(A, 'posts/p1'))));
// bob deletes account: removes himself from alice.friends, deletes own docs
await t('bob removes self from alice friends', ok(updateDoc(doc(B, 'users/alice'), { friends: [] })));
await t('bob deletes post', ok(deleteDoc(doc(B, 'posts/p1'))));
await t('bob deletes private', ok(deleteDoc(doc(B, 'users/bob/private/profile'))));
await t('bob deletes profile', ok(deleteDoc(doc(B, 'users/bob'))));
await env.cleanup(); console.log(`${n} passed`);

import * as admin from "firebase-admin";

interface UsageResult {
  allowed: boolean;
  remaining: number;
}

export async function checkAndIncrementUsage(
  uid: string,
  dailyLimit: number,
  isPaidUser: boolean
): Promise<UsageResult> {
  if (isPaidUser) {
    return { allowed: true, remaining: -1 };
  }

  const db = admin.firestore();
  const docRef = db.collection("usage").doc(uid);
  const today = new Date().toISOString().split("T")[0];

  return db.runTransaction(async (transaction) => {
    const doc = await transaction.get(docRef);
    const data = doc.data();

    let count = 0;

    if (data && data.date === today) {
      count = data.count || 0;
    }

    if (count >= dailyLimit) {
      return { allowed: false, remaining: 0 };
    }

    const newCount = count + 1;
    transaction.set(docRef, { count: newCount, date: today }, { merge: true });

    return { allowed: true, remaining: dailyLimit - newCount };
  });
}

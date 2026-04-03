import { onCall, HttpsError } from "firebase-functions/v2/https";
import Anthropic from "@anthropic-ai/sdk";
import { checkAndIncrementUsage } from "./usage";
import {
  CLAUDE_MODEL,
  FREE_TIER_DAILY_LIMIT,
  SYSTEM_PROMPT,
  MAX_PROMPT_LENGTH,
  MAX_OUTPUT_TOKENS,
} from "./config";

const anthropic = new Anthropic();

export const boostPrompt = onCall(
  {
    secrets: ["ANTHROPIC_API_KEY"],
    memory: "512MiB",
    maxInstances: 10,
    timeoutSeconds: 60,
  },
  async (request) => {
    // 1. Verify authentication
    if (!request.auth) {
      throw new HttpsError("unauthenticated", "You must be signed in to use PromptBoost.");
    }

    // 2. Validate input
    const prompt = request.data?.prompt;
    if (!prompt || typeof prompt !== "string") {
      throw new HttpsError("invalid-argument", "A prompt string is required.");
    }
    if (prompt.length > MAX_PROMPT_LENGTH) {
      throw new HttpsError(
        "invalid-argument",
        `Prompt must be under ${MAX_PROMPT_LENGTH} characters.`
      );
    }

    // 3. Check usage limits
    const isPaid = request.auth.token.paid === true;
    const usage = await checkAndIncrementUsage(
      request.auth.uid,
      FREE_TIER_DAILY_LIMIT,
      isPaid
    );

    if (!usage.allowed) {
      throw new HttpsError(
        "resource-exhausted",
        "Daily boost limit reached. Upgrade to Pro for unlimited boosts!"
      );
    }

    // 4. Call Claude API
    try {
      const message = await anthropic.messages.create({
        model: CLAUDE_MODEL,
        max_tokens: MAX_OUTPUT_TOKENS,
        system: SYSTEM_PROMPT,
        messages: [{ role: "user", content: prompt }],
      });

      const boostedPrompt =
        message.content[0].type === "text" ? message.content[0].text : "";

      return {
        boostedPrompt,
        remainingUsage: usage.remaining,
      };
    } catch (error) {
      console.error("Claude API error:", error);
      throw new HttpsError("internal", "Failed to boost prompt. Please try again.");
    }
  }
);

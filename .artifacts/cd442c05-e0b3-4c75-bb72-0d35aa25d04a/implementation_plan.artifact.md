# AI Designer Enhancement Plan

This plan focuses on improving the design quality, reliability, and user experience of the AI Designer app by refining AI interactions and robustly handling local storage.

## Proposed Changes

### 1. AI Prompt Engineering & Influence
- **Refine Prompt Logic**: Enhance `PromptBuilder.kt` to generate more "Vogue-style" fashion prompts.
- **Fabric Influence**: Since Pollinations doesn't support direct image-to-image via URL, I will implement a strategy where the `fabricDescription` is used more prominently.
- **Remove Unused Services**: Clean up references to Replicate and other unused paid placeholders.

#### [MODIFY] [PromptBuilder.kt](file:///C:/Users/ADAMOS/My%20Android%20Projects/AIDesigner/app/src/main/java/com/adamos/aidesigner/util/PromptBuilder.kt)
- Remove `buildReplicatePrompt`.
- Simplify and improve `buildDallEPrompt` (renamed to `buildFashionPrompt`).

#### [MODIFY] [Constants.kt](file:///C:/Users/ADAMOS/My%20Android%20Projects/AIDesigner/app/src/main/java/com/adamos/aidesigner/util/Constants.kt)
- Remove `IMGBB_API_KEY` if not used (user wants to remove unused paid/placeholder code).

### 2. Reliability & Generation
- **Retry Logic**: Implement a retry mechanism in `DesignRepository.kt` to handle transient network issues or AI service timeouts.
- **Better Error Messaging**: Provide clearer feedback when the AI service fails.

#### [MODIFY] [DesignRepository.kt](file:///C:/Users/ADAMOS/My%20Android%20Projects/AIDesigner/app/src/main/java/com/adamos/aidesigner/repository/DesignRepository.kt)
- Add retry logic to the flow.
- Clean up unused helper calls.

### 3. Image Management (Caching & Gallery)
- **Caching**: Ensure Glide is configured for aggressive caching.
- **Real Gallery Saving**: Verify and improve the `saveBitmapToGallery` logic to ensure it works across all Android versions (API 26-34).

#### [MODIFY] [MainActivity.kt](file:///C:/Users/ADAMOS/My%20Android%20Projects/AIDesigner/app/src/main/java/com/adamos/aidesigner/MainActivity.kt)
- Refine `saveBitmapToGallery` for better error handling and success feedback.
- Remove unused "paid service" mentions in dialogs.

## Verification Plan

### Automated Tests
- Run `:app:assembleDebug` to ensure no regressions in build logic.

### Manual Verification
- Generate a design and verify the "Save to Gallery" functionality works.
- Verify that "Male/Female" and "Body Shape" selections result in visually distinct AI outputs.
- Test "Retry" behavior by temporarily disabling internet during generation.

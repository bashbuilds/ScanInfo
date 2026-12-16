
const express = require("express");
const cors = require("cors");
const OpenAI = require("openai");
require("dotenv").config();
console.log(
    "OpenAI API key loaded:",
    Boolean(process.env.OPENAI_API_KEY)
);

const app = express();
const PORT = 3000;

const openai = new OpenAI({
    apiKey: process.env.OPENAI_API_KEY
});

app.use(cors());
app.use(express.json({ limit: "15mb" }));

// Check that the server is running.
app.get("/", (req, res) => {
    res.json({
        message: "ScanInfo backend is running!"
    });
});

// Receive and analyze an image.
app.post("/analyze", async (req, res) => {
    console.log("========== /analyze REQUEST RECEIVED ==========");

    try {
        console.log("Request body received:", Boolean(req.body));
        console.log("Image received:", Boolean(req.body?.image));

        const { image } = req.body || {};

        if (!image) {
            return res.status(400).json({
                error: "Image is required"
            });
        }

        if (!image.startsWith("data:image/")) {
            return res.status(400).json({
                error: "Please provide an image data URL"
            });
        }

        const response = await openai.responses.create({
            // Use a vision-capable model available to your API account.
            model: "gpt-4.1-mini",
            input: [
                {
                    role: "user",
                    content: [
                        {
                            type: "input_text",
                            text: `You are ScanInfo, an AI visual
identification assistant.

Identify the main object in the image.

Return:
- Its name
- Its category
- A simple description
- Three to five practical uses
- Three to five interesting facts

Be accurate. If you cannot identify the exact object,
say so rather than inventing details.`
                        },
                        {
                            type: "input_image",
                            image_url: image,
                            detail: "auto"
                        }
                    ]
                }
            ],
            text: {
                format: {
                    type: "json_schema",
                    name: "scan_result",
                    strict: true,
                    schema: {
                        type: "object",
                        properties: {
                            name: { type: "string" },
                            category: { type: "string" },
                            description: { type: "string" },
                            uses: {
                                type: "array",
                                items: { type: "string" }
                            },
                            facts: {
                                type: "array",
                                items: { type: "string" }
                            }
                        },
                        required: [
                            "name",
                            "category",
                            "description",
                            "uses",
                            "facts"
                        ],
                        additionalProperties: false
                    }
                }
            }
        });

        const result = JSON.parse(response.output_text);
        res.json(result);

    } catch (error) {
        console.error("Image analysis failed:");
        console.error("Message:", error.message);
        console.error("Status:", error.status);
        console.error("Code:", error.code);

        res.status(500).json({
            error: "Unable to analyze image",
            details: error.message
        });
    }
});

app.listen(PORT, "0.0.0.0", () => {
    console.log(`ScanInfo server running on port ${PORT}`);
});

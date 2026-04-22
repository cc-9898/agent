# Medical Agent V1

V1 is a runnable skeleton for a pneumonia risk-assessment workflow with real integration placeholders.

## What it does

- Accepts `ctSummary`, `admissionRecord`, `courseRecord`, and `checkIndicators`
- Sanitizes sensitive input with a local regex fallback and a Python-script extension point
- Checks whether the required modalities are complete
- Uses a V1 scoring workflow:
  - full modalities: `multimodal score * 0.7 + lora score * 0.3`
  - incomplete modalities: `lora score` only
- Splits the result into `LOW`, `MEDIUM`, and `HIGH`
- Returns summary, advice, and metadata showing which scoring path was used

## Workflow

1. `InputGovernanceAgent`: sanitize input and check missing modalities
2. `ScoringAgent`: call LoRA/LLM scoring and optional multimodal scoring
3. `ReviewAgent`: convert scores into risk levels and review suggestions
4. `InterventionAgent`: format the final response

## Run

Use JDK 17:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-17.0.4.101-hotspot'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd spring-boot:run
```

Then open:

- `http://localhost:8080/index.html`

## Test

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-17.0.4.101-hotspot'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd test
```

## DashScope / Bailian configuration

Set your API key before startup:

```powershell
$env:DASHSCOPE_API_KEY='your-api-key'
$env:DASHSCOPE_MODEL='qwen-plus'
```

The project uses the OpenAI-compatible endpoint:

- `https://dashscope.aliyuncs.com/compatible-mode/v1`

## Python multimodal placeholder

Configure the Python service URL when you are ready:

```properties
medical-agent.multimodal.endpoint=http://127.0.0.1:8001/score
```

Expected response:

```json
{
  "score": 0.82
}
```

## Python privacy sanitizer placeholder

When you have the script, configure:

```properties
medical-agent.python-sanitizer.enabled=true
medical-agent.python-sanitizer.script-path=python/privacy_sanitizer.py
```

Expected script contract:

- input: one JSON object from stdin, same shape as `CaseEvaluationRequest`
- output: one JSON object to stdout, same shape as `CaseEvaluationRequest`

## What you need to give me next

For the Python multimodal model:

- service type: `HTTP service` or `local python script`
- request schema: field names and data format
- response schema: score field name, probability range, optional explanation fields
- startup command: how to run the service locally
- dependencies: conda env / pip requirements

For the privacy script:

- script path
- input/output JSON contract
- whether it only masks fields or also extracts structured fields

For the LoRA / Bailian model:

- model name in DashScope
- expected output schema if you want stricter parsing
- whether you want plain advice or structured JSON with more fields

## Example request

```http
POST /api/v1/cases/evaluate
Content-Type: application/json

{
  "ctSummary": "双肺可见磨玻璃影并伴随局部实变",
  "admissionRecord": "患者发热、咳嗽并有呼吸困难，联系电话13800138000",
  "courseRecord": "病程中高热持续，血氧下降",
  "checkIndicators": "白细胞升高，C反应蛋白升高"
}
```

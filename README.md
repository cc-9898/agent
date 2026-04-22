# Medical Agent V0

V0 is a minimal runnable demo for a pneumonia risk-assessment agent workflow.

## What it does

- Accepts `ctSummary`, `admissionRecord`, `courseRecord`, and `checkIndicators`
- Checks whether the required modalities are complete
- Uses a simplified scoring workflow:
  - full modalities: `multimodal score * 0.7 + lora score * 0.3`
  - incomplete modalities: `lora score` only
- Splits the result into `LOW`, `MEDIUM`, and `HIGH`
- Returns a short summary and basic advice

## Workflow

1. `InputGovernanceAgent`: sanitize input and check missing modalities
2. `ScoringAgent`: calculate simplified demo scores
3. `ReviewAgent`: convert scores into risk levels and review suggestions
4. `InterventionAgent`: format the final response

## Run

Use JDK 17:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-17.0.4.101-hotspot'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd spring-boot:run
```

## Test

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-17.0.4.101-hotspot'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd test
```

## Example request

```http
POST /api/v1/cases/evaluate
Content-Type: application/json

{
  "ctSummary": "双肺可见磨玻璃影并伴随局部实变",
  "admissionRecord": "患者发热、咳嗽并有呼吸困难",
  "courseRecord": "病程中高热持续，血氧下降",
  "checkIndicators": "白细胞升高，C反应蛋白升高"
}
```

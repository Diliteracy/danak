package org.danakapp.danak.fixtures

object ApiResponseFixtures {
    fun getSuccessfulAuthenticateResponseBody() = """
    {
        "id_token": "something"
    }
""".trimIndent()

    fun getSuccessfulRecoverUserResponseBody() = """
    {
      "id": 0,
      "createTimeStamp": "2025-02-05T14:29:06.229Z",
      "updateTimeStamp": "2025-02-05T14:29:06.229Z",
      "firstName": "string",
      "lastName": "string",
      "email": "string",
      "description": "string",
      "recoveryPhrase": "string",
      "archived": true,
      "tablet": {
        "id": 0,
        "createTimeStamp": "2025-02-05T14:29:06.229Z",
        "updateTimeStamp": "2025-02-05T14:29:06.229Z",
        "identifier": "string",
        "tag": "string",
        "name": "string",
        "androidId": "string",
        "macId": "string",
        "model": "string",
        "description": "string",
        "archived": true,
        "center": {
          "id": 0,
          "createTimeStamp": "2025-02-05T14:29:06.229Z",
          "updateTimeStamp": "2025-02-05T14:29:06.229Z",
          "name": "string",
          "city": "string",
          "country": "string",
          "archived": true,
          "centerType": "SCHOOL",
          "latitude": 0,
          "longitude": 0,
          "archivedBy": {
            "id": 0,
            "login": "string",
            "email": "string",
            "password": "string",
            "firstName": "string",
            "lastName": "string"
          },
          "createdBy": {
            "id": 0,
            "login": "string",
            "email": "string",
            "password": "string",
            "firstName": "string",
            "lastName": "string"
          },
          "modifiedBy": {
            "id": 0,
            "login": "string",
            "email": "string",
            "password": "string",
            "firstName": "string",
            "lastName": "string"
          },
          "tabletCount": 0,
          "facilitators": [
            {
              "id": 0,
              "createTimeStamp": "2025-02-05T14:29:06.229Z",
              "updateTimeStamp": "2025-02-05T14:29:06.229Z",
              "name": "string",
              "familyName": "string",
              "email": "string",
              "password": "string",
              "city": "string",
              "country": "string",
              "nationalCode": "string",
              "educationType": "SCHOOL",
              "education": "string",
              "occupation": "string",
              "workPlace": "string",
              "workPlacePhone": "string",
              "archived": true,
              "otpPhoneCode": 0,
              "otpPhoneEnable": true,
              "otpPhoneSentTimeStamp": "2025-02-05T14:29:06.229Z",
              "latitude": 0,
              "longitude": 0,
              "uid": "string",
              "user": {
                "id": 0,
                "login": "string",
                "email": "string",
                "password": "string",
                "firstName": "string",
                "lastName": "string"
              },
              "archivedBy": {
                "id": 0,
                "login": "string",
                "email": "string",
                "password": "string",
                "firstName": "string",
                "lastName": "string"
              },
              "createdBy": {
                "id": 0,
                "login": "string",
                "email": "string",
                "password": "string",
                "firstName": "string",
                "lastName": "string"
              },
              "modifiedBy": {
                "id": 0,
                "login": "string",
                "email": "string",
                "password": "string",
                "firstName": "string",
                "lastName": "string"
              },
              "numberOfCenters": 0,
              "groups": [
                "string"
              ],
              "childrens": [
                "string"
              ],
              "tablets": [
                "string"
              ],
              "activities": [
                {
                  "id": 0,
                  "createTimeStamp": "2025-02-05T14:29:06.229Z",
                  "updateTimeStamp": "2025-02-05T14:29:06.229Z",
                  "deviceTimeStamp": "2025-02-05T14:29:06.229Z",
                  "listName": "string",
                  "total": 0,
                  "completed": 0,
                  "uniqueName": "string",
                  "version": "string",
                  "description": "string",
                  "lastChange": 0,
                  "activityId": 0
                }
              ],
              "watching": true
            }
          ],
          "childrens": [
            "string"
          ],
          "devices": [
            "string"
          ],
          "activities": [
            {
              "id": 0,
              "createTimeStamp": "2025-02-05T14:29:06.229Z",
              "updateTimeStamp": "2025-02-05T14:29:06.229Z",
              "deviceTimeStamp": "2025-02-05T14:29:06.229Z",
              "listName": "string",
              "total": 0,
              "completed": 0,
              "uniqueName": "string",
              "version": "string",
              "description": "string",
              "lastChange": 0,
              "activityId": 0
            }
          ],
          "watching": true
        },
        "childrens": [
          "string"
        ],
        "donor": {
          "id": 0,
          "createTimeStamp": "2025-02-05T14:29:06.229Z",
          "updateTimeStamp": "2025-02-05T14:29:06.229Z",
          "name": "string",
          "familyName": "string",
          "email": "string",
          "password": "string",
          "city": "string",
          "country": "string",
          "nationalCode": "string",
          "educationType": "SCHOOL",
          "education": "string",
          "occupation": "string",
          "workPlace": "string",
          "workPlacePhone": "string",
          "archived": true,
          "otpPhoneCode": 0,
          "otpPhoneEnable": true,
          "otpPhoneSentTimeStamp": "2025-02-05T14:29:06.229Z",
          "latitude": 0,
          "longitude": 0,
          "uid": "string",
          "user": {
            "id": 0,
            "login": "string",
            "email": "string",
            "password": "string",
            "firstName": "string",
            "lastName": "string"
          },
          "archivedBy": {
            "id": 0,
            "login": "string",
            "email": "string",
            "password": "string",
            "firstName": "string",
            "lastName": "string"
          },
          "createdBy": {
            "id": 0,
            "login": "string",
            "email": "string",
            "password": "string",
            "firstName": "string",
            "lastName": "string"
          },
          "modifiedBy": {
            "id": 0,
            "login": "string",
            "email": "string",
            "password": "string",
            "firstName": "string",
            "lastName": "string"
          },
          "numberOfCenters": 0,
          "groups": [
            "string"
          ],
          "childrens": [
            "string"
          ],
          "tablets": [
            "string"
          ],
          "activities": [
            {
              "id": 0,
              "createTimeStamp": "2025-02-05T14:29:06.230Z",
              "updateTimeStamp": "2025-02-05T14:29:06.230Z",
              "deviceTimeStamp": "2025-02-05T14:29:06.230Z",
              "listName": "string",
              "total": 0,
              "completed": 0,
              "uniqueName": "string",
              "version": "string",
              "description": "string",
              "lastChange": 0,
              "activityId": 0
            }
          ],
          "watching": true
        },
        "archivedBy": {
          "id": 0,
          "login": "string",
          "email": "string",
          "password": "string",
          "firstName": "string",
          "lastName": "string"
        },
        "modifiedBy": {
          "id": 0,
          "login": "string",
          "email": "string",
          "password": "string",
          "firstName": "string",
          "lastName": "string"
        },
        "numberOfUsers": 0,
        "watching": true,
        "activities": [
          {
            "id": 0,
            "createTimeStamp": "2025-02-05T14:29:06.230Z",
            "updateTimeStamp": "2025-02-05T14:29:06.230Z",
            "deviceTimeStamp": "2025-02-05T14:29:06.230Z",
            "listName": "string",
            "total": 0,
            "completed": 0,
            "uniqueName": "string",
            "version": "string",
            "description": "string",
            "lastChange": 0,
            "activityId": 0
          }
        ]
      },
      "archivedBy": {
        "id": 0,
        "login": "string",
        "email": "string",
        "password": "string",
        "firstName": "string",
        "lastName": "string"
      },
      "modifiedBy": {
        "id": 0,
        "login": "string",
        "email": "string",
        "password": "string",
        "firstName": "string",
        "lastName": "string"
      },
      "oneMonthChange": 0,
      "threeMonthChange": 0,
      "sixMonthChange": 0,
      "lastActivity": "2025-02-05T14:29:06.230Z",
      "verified": true,
      "activities": [
        {
          "id": 0,
          "createTimeStamp": "2025-02-05T14:29:06.230Z",
          "updateTimeStamp": "2025-02-05T14:29:06.230Z",
          "deviceTimeStamp": "2025-02-05T14:29:06.230Z",
          "listName": "string",
          "total": 0,
          "completed": 0,
          "uniqueName": "string",
          "version": "string",
          "description": "string",
          "lastChange": 0,
          "activityId": 0
        }
      ],
      "diags": [
        {
          "id": 0,
          "unitId": "string",
          "listName": "string",
          "diagnosticsUnitStepInList": 0,
          "totalQuestionsCount": 0,
          "wrongQuestionsCount": 0,
          "startTimestamp": "2025-02-05T14:29:06.230Z",
          "doneTimestamp": "2025-02-05T14:29:06.230Z",
          "isDoneTimestampReliable": true,
          "tabletUser": "string",
          "diagQuestions": [
            {
              "id": 0,
              "eventId": "string",
              "questionResult": "CORRECT",
              "parameters": "string",
              "correctAnswers": "string",
              "diagnostics": "string"
            }
          ]
        }
      ],
      "watching": true
    }
""".trimIndent()

    fun getSuccessfulGetDeviceInfoByAndroidId(deviceIdentifier: String?) = """
        {
          "id": 0,
          "createTimeStamp": "2025-02-17T10:55:54.806Z",
          "updateTimeStamp": "2025-02-17T10:55:54.806Z",
          "identifier": ${deviceIdentifier?.let { "\"$it\"" }},
          "tag": "string",
          "name": "string",
          "androidId": "string",
          "macId": "string",
          "model": "string",
          "description": "string",
          "archived": true,
          "center": {
            "id": 0,
            "createTimeStamp": "2025-02-17T10:55:54.806Z",
            "updateTimeStamp": "2025-02-17T10:55:54.806Z",
            "name": "string",
            "city": "string",
            "country": "string",
            "archived": true,
            "centerType": "SCHOOL",
            "latitude": 0,
            "longitude": 0,
            "archivedBy": {
              "id": 0,
              "login": "string",
              "email": "string",
              "password": "string",
              "firstName": "string",
              "lastName": "string"
            },
            "createdBy": {
              "id": 0,
              "login": "string",
              "email": "string",
              "password": "string",
              "firstName": "string",
              "lastName": "string"
            },
            "modifiedBy": {
              "id": 0,
              "login": "string",
              "email": "string",
              "password": "string",
              "firstName": "string",
              "lastName": "string"
            },
            "tabletCount": 0,
            "facilitators": [
              {
                "id": 0,
                "createTimeStamp": "2025-02-17T10:55:54.806Z",
                "updateTimeStamp": "2025-02-17T10:55:54.806Z",
                "name": "string",
                "familyName": "string",
                "email": "string",
                "password": "string",
                "city": "string",
                "country": "string",
                "nationalCode": "string",
                "educationType": "SCHOOL",
                "education": "string",
                "occupation": "string",
                "workPlace": "string",
                "workPlacePhone": "string",
                "archived": true,
                "otpPhoneCode": 0,
                "otpPhoneEnable": true,
                "otpPhoneSentTimeStamp": "2025-02-17T10:55:54.806Z",
                "latitude": 0,
                "longitude": 0,
                "uid": "string",
                "user": {
                  "id": 0,
                  "login": "string",
                  "email": "string",
                  "password": "string",
                  "firstName": "string",
                  "lastName": "string"
                },
                "archivedBy": {
                  "id": 0,
                  "login": "string",
                  "email": "string",
                  "password": "string",
                  "firstName": "string",
                  "lastName": "string"
                },
                "createdBy": {
                  "id": 0,
                  "login": "string",
                  "email": "string",
                  "password": "string",
                  "firstName": "string",
                  "lastName": "string"
                },
                "modifiedBy": {
                  "id": 0,
                  "login": "string",
                  "email": "string",
                  "password": "string",
                  "firstName": "string",
                  "lastName": "string"
                },
                "numberOfCenters": 0,
                "groups": [
                  "string"
                ],
                "childrens": [
                  {
                    "id": 0,
                    "createTimeStamp": "2025-02-17T10:55:54.807Z",
                    "updateTimeStamp": "2025-02-17T10:55:54.807Z",
                    "firstName": "string",
                    "lastName": "string",
                    "email": "string",
                    "description": "string",
                    "recoveryPhrase": "string",
                    "archived": true,
                    "tablet": "string",
                    "archivedBy": {
                      "id": 0,
                      "login": "string",
                      "email": "string",
                      "password": "string",
                      "firstName": "string",
                      "lastName": "string"
                    },
                    "modifiedBy": {
                      "id": 0,
                      "login": "string",
                      "email": "string",
                      "password": "string",
                      "firstName": "string",
                      "lastName": "string"
                    },
                    "oneMonthChange": 0,
                    "threeMonthChange": 0,
                    "sixMonthChange": 0,
                    "lastActivity": "2025-02-17T10:55:54.807Z",
                    "verified": true,
                    "activities": [
                      {
                        "id": 0,
                        "createTimeStamp": "2025-02-17T10:55:54.807Z",
                        "updateTimeStamp": "2025-02-17T10:55:54.807Z",
                        "deviceTimeStamp": "2025-02-17T10:55:54.807Z",
                        "listName": "string",
                        "total": 0,
                        "completed": 0,
                        "uniqueName": "string",
                        "version": "string",
                        "description": "string",
                        "lastChange": 0,
                        "activityId": 0
                      }
                    ],
                    "diags": [
                      {
                        "id": 0,
                        "unitId": "string",
                        "listName": "string",
                        "diagnosticsUnitStepInList": 0,
                        "totalQuestionsCount": 0,
                        "wrongQuestionsCount": 0,
                        "startTimestamp": "2025-02-17T10:55:54.807Z",
                        "doneTimestamp": "2025-02-17T10:55:54.807Z",
                        "isDoneTimestampReliable": true,
                        "tabletUser": "string",
                        "diagQuestions": [
                          {
                            "id": 0,
                            "eventId": "string",
                            "questionResult": "CORRECT",
                            "parameters": "string",
                            "correctAnswers": "string",
                            "diagnostics": "string"
                          }
                        ]
                      }
                    ],
                    "watching": true
                  }
                ],
                "tablets": [
                  "string"
                ],
                "activities": [
                  {
                    "id": 0,
                    "createTimeStamp": "2025-02-17T10:55:54.807Z",
                    "updateTimeStamp": "2025-02-17T10:55:54.807Z",
                    "deviceTimeStamp": "2025-02-17T10:55:54.807Z",
                    "listName": "string",
                    "total": 0,
                    "completed": 0,
                    "uniqueName": "string",
                    "version": "string",
                    "description": "string",
                    "lastChange": 0,
                    "activityId": 0
                  }
                ],
                "watching": true
              }
            ],
            "childrens": [
              {
                "id": 0,
                "createTimeStamp": "2025-02-17T10:55:54.807Z",
                "updateTimeStamp": "2025-02-17T10:55:54.807Z",
                "firstName": "string",
                "lastName": "string",
                "email": "string",
                "description": "string",
                "recoveryPhrase": "string",
                "archived": true,
                "tablet": "string",
                "archivedBy": {
                  "id": 0,
                  "login": "string",
                  "email": "string",
                  "password": "string",
                  "firstName": "string",
                  "lastName": "string"
                },
                "modifiedBy": {
                  "id": 0,
                  "login": "string",
                  "email": "string",
                  "password": "string",
                  "firstName": "string",
                  "lastName": "string"
                },
                "oneMonthChange": 0,
                "threeMonthChange": 0,
                "sixMonthChange": 0,
                "lastActivity": "2025-02-17T10:55:54.807Z",
                "verified": true,
                "activities": [
                  {
                    "id": 0,
                    "createTimeStamp": "2025-02-17T10:55:54.807Z",
                    "updateTimeStamp": "2025-02-17T10:55:54.807Z",
                    "deviceTimeStamp": "2025-02-17T10:55:54.807Z",
                    "listName": "string",
                    "total": 0,
                    "completed": 0,
                    "uniqueName": "string",
                    "version": "string",
                    "description": "string",
                    "lastChange": 0,
                    "activityId": 0
                  }
                ],
                "diags": [
                  {
                    "id": 0,
                    "unitId": "string",
                    "listName": "string",
                    "diagnosticsUnitStepInList": 0,
                    "totalQuestionsCount": 0,
                    "wrongQuestionsCount": 0,
                    "startTimestamp": "2025-02-17T10:55:54.807Z",
                    "doneTimestamp": "2025-02-17T10:55:54.807Z",
                    "isDoneTimestampReliable": true,
                    "tabletUser": "string",
                    "diagQuestions": [
                      {
                        "id": 0,
                        "eventId": "string",
                        "questionResult": "CORRECT",
                        "parameters": "string",
                        "correctAnswers": "string",
                        "diagnostics": "string"
                      }
                    ]
                  }
                ],
                "watching": true
              }
            ],
            "devices": [
              "string"
            ],
            "activities": [
              {
                "id": 0,
                "createTimeStamp": "2025-02-17T10:55:54.807Z",
                "updateTimeStamp": "2025-02-17T10:55:54.807Z",
                "deviceTimeStamp": "2025-02-17T10:55:54.807Z",
                "listName": "string",
                "total": 0,
                "completed": 0,
                "uniqueName": "string",
                "version": "string",
                "description": "string",
                "lastChange": 0,
                "activityId": 0
              }
            ],
            "watching": true
          },
          "childrens": [
            {
              "id": 0,
              "createTimeStamp": "2025-02-17T10:55:54.807Z",
              "updateTimeStamp": "2025-02-17T10:55:54.807Z",
              "firstName": "string",
              "lastName": "string",
              "email": "string",
              "description": "string",
              "recoveryPhrase": "string",
              "archived": true,
              "tablet": "string",
              "archivedBy": {
                "id": 0,
                "login": "string",
                "email": "string",
                "password": "string",
                "firstName": "string",
                "lastName": "string"
              },
              "modifiedBy": {
                "id": 0,
                "login": "string",
                "email": "string",
                "password": "string",
                "firstName": "string",
                "lastName": "string"
              },
              "oneMonthChange": 0,
              "threeMonthChange": 0,
              "sixMonthChange": 0,
              "lastActivity": "2025-02-17T10:55:54.807Z",
              "verified": true,
              "activities": [
                {
                  "id": 0,
                  "createTimeStamp": "2025-02-17T10:55:54.807Z",
                  "updateTimeStamp": "2025-02-17T10:55:54.807Z",
                  "deviceTimeStamp": "2025-02-17T10:55:54.807Z",
                  "listName": "string",
                  "total": 0,
                  "completed": 0,
                  "uniqueName": "string",
                  "version": "string",
                  "description": "string",
                  "lastChange": 0,
                  "activityId": 0
                }
              ],
              "diags": [
                {
                  "id": 0,
                  "unitId": "string",
                  "listName": "string",
                  "diagnosticsUnitStepInList": 0,
                  "totalQuestionsCount": 0,
                  "wrongQuestionsCount": 0,
                  "startTimestamp": "2025-02-17T10:55:54.807Z",
                  "doneTimestamp": "2025-02-17T10:55:54.807Z",
                  "isDoneTimestampReliable": true,
                  "tabletUser": "string",
                  "diagQuestions": [
                    {
                      "id": 0,
                      "eventId": "string",
                      "questionResult": "CORRECT",
                      "parameters": "string",
                      "correctAnswers": "string",
                      "diagnostics": "string"
                    }
                  ]
                }
              ],
              "watching": true
            }
          ],
          "donor": {
            "id": 0,
            "createTimeStamp": "2025-02-17T10:55:54.807Z",
            "updateTimeStamp": "2025-02-17T10:55:54.807Z",
            "name": "string",
            "familyName": "string",
            "email": "string",
            "password": "string",
            "city": "string",
            "country": "string",
            "nationalCode": "string",
            "educationType": "SCHOOL",
            "education": "string",
            "occupation": "string",
            "workPlace": "string",
            "workPlacePhone": "string",
            "archived": true,
            "otpPhoneCode": 0,
            "otpPhoneEnable": true,
            "otpPhoneSentTimeStamp": "2025-02-17T10:55:54.807Z",
            "latitude": 0,
            "longitude": 0,
            "uid": "string",
            "user": {
              "id": 0,
              "login": "string",
              "email": "string",
              "password": "string",
              "firstName": "string",
              "lastName": "string"
            },
            "archivedBy": {
              "id": 0,
              "login": "string",
              "email": "string",
              "password": "string",
              "firstName": "string",
              "lastName": "string"
            },
            "createdBy": {
              "id": 0,
              "login": "string",
              "email": "string",
              "password": "string",
              "firstName": "string",
              "lastName": "string"
            },
            "modifiedBy": {
              "id": 0,
              "login": "string",
              "email": "string",
              "password": "string",
              "firstName": "string",
              "lastName": "string"
            },
            "numberOfCenters": 0,
            "groups": [
              "string"
            ],
            "childrens": [
              {
                "id": 0,
                "createTimeStamp": "2025-02-17T10:55:54.807Z",
                "updateTimeStamp": "2025-02-17T10:55:54.807Z",
                "firstName": "string",
                "lastName": "string",
                "email": "string",
                "description": "string",
                "recoveryPhrase": "string",
                "archived": true,
                "tablet": "string",
                "archivedBy": {
                  "id": 0,
                  "login": "string",
                  "email": "string",
                  "password": "string",
                  "firstName": "string",
                  "lastName": "string"
                },
                "modifiedBy": {
                  "id": 0,
                  "login": "string",
                  "email": "string",
                  "password": "string",
                  "firstName": "string",
                  "lastName": "string"
                },
                "oneMonthChange": 0,
                "threeMonthChange": 0,
                "sixMonthChange": 0,
                "lastActivity": "2025-02-17T10:55:54.807Z",
                "verified": true,
                "activities": [
                  {
                    "id": 0,
                    "createTimeStamp": "2025-02-17T10:55:54.807Z",
                    "updateTimeStamp": "2025-02-17T10:55:54.807Z",
                    "deviceTimeStamp": "2025-02-17T10:55:54.807Z",
                    "listName": "string",
                    "total": 0,
                    "completed": 0,
                    "uniqueName": "string",
                    "version": "string",
                    "description": "string",
                    "lastChange": 0,
                    "activityId": 0
                  }
                ],
                "diags": [
                  {
                    "id": 0,
                    "unitId": "string",
                    "listName": "string",
                    "diagnosticsUnitStepInList": 0,
                    "totalQuestionsCount": 0,
                    "wrongQuestionsCount": 0,
                    "startTimestamp": "2025-02-17T10:55:54.807Z",
                    "doneTimestamp": "2025-02-17T10:55:54.807Z",
                    "isDoneTimestampReliable": true,
                    "tabletUser": "string",
                    "diagQuestions": [
                      {
                        "id": 0,
                        "eventId": "string",
                        "questionResult": "CORRECT",
                        "parameters": "string",
                        "correctAnswers": "string",
                        "diagnostics": "string"
                      }
                    ]
                  }
                ],
                "watching": true
              }
            ],
            "tablets": [
              "string"
            ],
            "activities": [
              {
                "id": 0,
                "createTimeStamp": "2025-02-17T10:55:54.807Z",
                "updateTimeStamp": "2025-02-17T10:55:54.807Z",
                "deviceTimeStamp": "2025-02-17T10:55:54.807Z",
                "listName": "string",
                "total": 0,
                "completed": 0,
                "uniqueName": "string",
                "version": "string",
                "description": "string",
                "lastChange": 0,
                "activityId": 0
              }
            ],
            "watching": true
          },
          "archivedBy": {
            "id": 0,
            "login": "string",
            "email": "string",
            "password": "string",
            "firstName": "string",
            "lastName": "string"
          },
          "modifiedBy": {
            "id": 0,
            "login": "string",
            "email": "string",
            "password": "string",
            "firstName": "string",
            "lastName": "string"
          },
          "numberOfUsers": 0,
          "watching": true,
          "activities": [
            {
              "id": 0,
              "createTimeStamp": "2025-02-17T10:55:54.807Z",
              "updateTimeStamp": "2025-02-17T10:55:54.807Z",
              "deviceTimeStamp": "2025-02-17T10:55:54.807Z",
              "listName": "string",
              "total": 0,
              "completed": 0,
              "uniqueName": "string",
              "version": "string",
              "description": "string",
              "lastChange": 0,
              "activityId": 0
            }
          ]
        }
    """.trimIndent()
}
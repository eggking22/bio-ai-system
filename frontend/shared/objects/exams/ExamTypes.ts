/** 与 Scala 试卷 API 显式对应，学生试题结构不包含答案。 */
export type Id={value:number};
export type Content={body:{statement:string;answer:boolean};explanation:string|null;difficulty:string;cognitiveLevel:string};
export type BankQuestion={id:Id;content:Content;reviewStatus:"pending"|"approved"|"rejected";provenance:{source:string}};
export type ExamSpec={nodeIds:{value:string}[];difficulty:string|null;totalQuestions:number;reviewStatus:string|null;source:string|null;includeRealExams:boolean};
export type Exam={id:Id;name:string;description:string|null;createdAt:string;ownerId:number;status:"draft"|"published"|"withdrawn";spec:ExamSpec|null;publication:{allStudents:boolean;studentIds:number[];allowRepeat:boolean;deadline:string|null;publishedAt:string}|null};
export type ExamQuestion={examId:Id;questionId:Id;order:number;score:number;snapshot:Content;nodeIds:{value:string}[]};
export type ExamDetail={exam:Exam;questions:ExamQuestion[]};
export type ExamDraftItem={questionId:Id;score:number;expectedContent:Content};
export type ExamPreview={questions:BankQuestion[];requested:number;actual:number;message:string|null};
export type StudentProfile={id:number;username:string;role:"student"};
export type StudentExam={id:number;name:string;description:string|null;deadline:string|null;allowRepeat:boolean;attempts:number;canSubmit:boolean;questions:{questionId:number;order:number;score:number;statement:string}[]};
export type ExamAnswer={questionId:number;selected:boolean};
export type ExamAttempt={id:string;examId:number;studentId:number;submissionKey:string;attemptNumber:number;score:number;totalScore:number;submittedAt:string;results:{questionId:number;selected:boolean;correct:boolean;score:number;answer:boolean;explanation:string|null}[]};

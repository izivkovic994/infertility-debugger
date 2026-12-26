import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject, Injectable, InjectionToken } from '@angular/core';
import type { Observable } from 'rxjs';
import { catchError, map, of } from 'rxjs';

import type { ApiError, AssessmentRequest, AssessmentResponse } from './contract';

/** The local backend. It accepts browser calls only from http://localhost:4200. */
export const API_BASE_URL = new InjectionToken<string>('API_BASE_URL', {
  factory: () => 'http://127.0.0.1:8080',
});

export type Failure =
  | { readonly kind: 'validation'; readonly errors: readonly ApiError[] }
  | { readonly kind: 'application' | 'internal' | 'no-response' };
export type Attempt = { readonly response: AssessmentResponse } | { readonly failure: Failure };

const APPLICATION_CODES = [
  'MALFORMED_REQUEST',
  'NOT_FOUND',
  'METHOD_NOT_ALLOWED',
  'NOT_ACCEPTABLE',
  'UNSUPPORTED_MEDIA_TYPE',
];

@Injectable({ providedIn: 'root' })
export class AssessmentApi {
  private readonly http = inject(HttpClient);
  private readonly url = `${inject(API_BASE_URL)}/api/assessments/evaluate`;

  evaluate(request: AssessmentRequest): Observable<Attempt> {
    return this.http.post<unknown>(this.url, request).pipe(
      map((body): Attempt =>
        isAssessment(body, request.caseId)
          ? { response: body }
          : { failure: { kind: 'no-response' } },
      ),
      catchError((error: unknown) => of<Attempt>({ failure: classify(error) })),
    );
  }
}

/** Uses status and code only; backend message text is ignored (FWF-083). */
function classify(error: unknown): Failure {
  if (
    !(error instanceof HttpErrorResponse) ||
    error.status === 0 ||
    error.ok ||
    error.status === 200
  ) {
    return { kind: 'no-response' };
  }
  const body = error.error as { code?: unknown; errors?: unknown } | null;
  const code = typeof body === 'object' ? body?.code : undefined;
  if (code === 'VALIDATION_FAILED' && Array.isArray(body?.errors)) {
    return { kind: 'validation', errors: body.errors as ApiError[] };
  }
  return { kind: APPLICATION_CODES.includes(code as string) ? 'application' : 'internal' };
}

function isAssessment(body: unknown, caseId: string): body is AssessmentResponse {
  const response = body as Partial<AssessmentResponse> | null;
  return (
    typeof response === 'object' &&
    response?.caseId === caseId &&
    [
      response.limitations,
      response.inputs,
      response.validationIssues,
      response.candidates,
      response.causeCoverage?.supportable,
      response.causeCoverage?.considerOnly,
      response.causeCoverage?.notEvaluated,
      response.missingClassifications,
      response.workupWithoutRecord,
      response.guidelineNotes,
      response.investigations,
      response.investigationRecordConflicts,
      response.logicalGroups,
      response.graphEdges,
      response.relationships?.reached,
      response.relationships?.notReached,
      response.coverage?.unresolvedTargets,
      response.coverage?.alternatives,
    ].every(Array.isArray)
  );
}

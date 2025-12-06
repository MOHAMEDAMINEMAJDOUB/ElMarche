import { Injectable } from '@angular/core';
import { HttpInterceptor, HttpRequest, HttpHandler, HttpEvent, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError, tap } from 'rxjs/operators';

@Injectable()
export class LoggingInterceptor implements HttpInterceptor {

  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    console.log(`🔥 HTTP Request: ${req.method} ${req.url}`);

    return next.handle(req).pipe(
      tap(event => {
        if (event.type === 4) { // HttpEventType.Response
          console.log(`✅ HTTP Success: ${req.method} ${req.url}`);
        }
      }),
      catchError((error: HttpErrorResponse) => {
        console.error(`❌ HTTP Error: ${req.method} ${req.url}`, error);

        // Log specific error details
        if (error.status === 0) {
          console.error('Network error - Backend may be down');
        } else if (error.status >= 400 && error.status < 500) {
          console.error('Client error:', error.message);
        } else if (error.status >= 500) {
          console.error('Server error:', error.message);
        }

        return throwError(() => error);
      })
    );
  }
}

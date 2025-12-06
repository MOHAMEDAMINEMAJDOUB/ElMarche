import { Injectable } from '@angular/core';
import { HttpInterceptor, HttpRequest, HttpHandler, HttpEvent, HttpResponse, HttpErrorResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { tap } from 'rxjs/operators';

@Injectable()
export class DebugInterceptor implements HttpInterceptor {

  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    console.log('🌐 HTTP Request:', req.method, req.url);
    console.log('🌐 Request headers:', req.headers.keys());

    const startTime = Date.now();

    return next.handle(req).pipe(
      tap({
        next: (event: HttpEvent<any>) => {
          if (event instanceof HttpResponse) {
            const elapsed = Date.now() - startTime;
            console.log('✅ HTTP Response:', req.method, req.url, `(${elapsed}ms)`);
            console.log('✅ Response status:', event.status);
            console.log('✅ Response body:', event.body);
          }
        },
        error: (error: HttpErrorResponse) => {
          const elapsed = Date.now() - startTime;
          console.error('❌ HTTP Error:', req.method, req.url, `(${elapsed}ms)`);
          console.error('❌ Error status:', error.status);
          console.error('❌ Error message:', error.message);
          console.error('❌ Error details:', error);
        }
      })
    );
  }
}

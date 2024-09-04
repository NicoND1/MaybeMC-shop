import {Injectable} from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {environment} from "../../environments/environment";
import {Observable, of} from "rxjs";
import {Pass} from "./pass-entities";

@Injectable({
  providedIn: 'root'
})
export class PassService {
  private readonly url: string;
  dummyPass = {
    id: 69,
    name: "Test",
    startTime: new Date(),
    endTime: new Date(),
    levels: [
      {
        id: 1,
        level: 1,
        experience: 10
      },
      {
        id: 2,
        level: 2,
        experience: 20
      },
      {
        id: 3,
        level: 3,
        experience: 30
      }
    ],
    rewards: [
      {
        id: 1,
        product: {
          type: "currency",
          jsonRaw: "{\"type\":\"currency\",\"key\":\"coins\",\"amount\":100}",
        },
        levels: [1, 2]
      }
    ]
  } as Pass;

  constructor(private http: HttpClient) {
    this.url = environment.shopUrl;
  }

  current(): Observable<Pass> {
    return of(this.dummyPass);
    //return this.http.get<Pass>(`${this.url}/api/v1/pass/current`);
  }

  listAll(): Observable<Pass[]> {
    //return of([this.dummyPass]);
    return this.http.get<Pass[]>(`${this.url}/api/v1/pass/all`);
  }

  find(id: number): Observable<Pass> {
    //return of(this.dummyPass);
    return this.http.get<Pass>(`${this.url}/api/v1/pass/find/${id}`);
  }

  create(name: string): Observable<number> {
    return this.http.post<number>(`${this.url}/api/v1/pass/create`, name);
  }

  update(pass: Pass): Observable<undefined> {
    return this.http.post<undefined>(`${this.url}/api/v1/pass/update`, pass);
  }
}

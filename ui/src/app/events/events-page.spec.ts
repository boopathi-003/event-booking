import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { BookingEvent } from './event.model';
import { EventsPage } from './events-page';

const JAZZ: BookingEvent = {
  id: 1,
  name: 'Jazz Night',
  startsAt: '2099-01-15T19:00:00',
  price: 800,
  seatsLeft: 5,
  venue: { id: 1, name: 'Blue Frog', city: 'Pune' },
};
const COMEDY: BookingEvent = {
  ...JAZZ,
  id: 2,
  name: 'Comedy Hour',
  seatsLeft: 0,
  venue: { id: 2, name: 'Town Hall', city: 'Mumbai' },
};

describe('EventsPage', () => {
  let fixture: ComponentFixture<EventsPage>;
  let page: HTMLElement;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ imports: [EventsPage], providers: [provideRouter([]), provideHttpClientTesting()] });
    fixture = TestBed.createComponent(EventsPage);
    page = fixture.nativeElement;
    http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  const request = () => http.expectOne('http://localhost:8080/events');
  const names = () => [...page.querySelectorAll('article h3')].map((h) => h.textContent);

  it('shows the events from the API with their seat labels', async () => {
    request().flush([JAZZ, COMEDY]);
    await fixture.whenStable();

    expect(names()).toEqual(['Jazz Night', 'Comedy Hour']);
    expect(page.textContent).toContain('Only 5 left');
    expect(page.textContent).toContain('Sold out');
  });

  it('filters by city and by text, and can clear the filters', async () => {
    request().flush([JAZZ, COMEDY]);
    await fixture.whenStable();

    const city = page.querySelector('select')!;
    city.value = 'Mumbai';
    city.dispatchEvent(new Event('change'));
    await fixture.whenStable();
    expect(names()).toEqual(['Comedy Hour']);

    const search = page.querySelector('input')!;
    search.value = 'jazz';
    search.dispatchEvent(new Event('input'));
    await fixture.whenStable();
    expect(names()).toEqual([]);

    page.querySelector('button')!.click();
    await fixture.whenStable();
    expect(names()).toEqual(['Jazz Night', 'Comedy Hour']);
    expect(city.value).toBe('');
  });

  it('loads the events again on the next visit, even after an error', async () => {
    request().error(new ProgressEvent('error'));
    await fixture.whenStable();
    fixture.destroy();

    fixture = TestBed.createComponent(EventsPage);
    page = fixture.nativeElement;
    fixture.detectChanges();
    request().flush([JAZZ]);
    await fixture.whenStable();
    expect(names()).toEqual(['Jazz Night']);
  });

  it('shows an error with a retry when the API is down', async () => {
    request().error(new ProgressEvent('error'));
    await fixture.whenStable();
    expect(page.textContent).toContain("We couldn't load the events");

    page.querySelector('button')!.click();
    fixture.detectChanges();
    request().flush([JAZZ]);
    await fixture.whenStable();
    expect(names()).toEqual(['Jazz Night']);
  });
});

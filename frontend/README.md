# Country-State Cascade — Frontend Architecture (`Angular SPA`)

> **Repository Path:** [`country-state-cascade/frontend`](https://github.com/coder-stat920715/country-state-cascade/tree/master/frontend)  
> **Parent Architecture:** [`country-state-cascade`](https://github.com/coder-stat920715/country-state-cascade)

A reactive, modular **Angular** Single-Page Application (SPA) engineered for zero-race-condition hierarchical cascading dropdowns (`Country` $\rightarrow$ `State` $\rightarrow$ `City`), client-side session caching, and seamless integration with the Spring Boot microservices backend.

---

## Table of Contents

1. [Visual Blueprints & UI Cascade Screenshots](#1-visual-blueprints--ui-cascade-screenshots)
2. [Frontend HLD & LLD: The C4 Model (Levels of Abstraction)](#2-frontend-hld--lld-the-c4-model-levels-of-abstraction)
   - [Level 1: System Context Diagram](#level-1-system-context-diagram)
   - [Level 2: Container Diagram (Browser Runtime)](#level-2-container-diagram-browser-runtime)
   - [Level 3: Component Diagram (Angular Modules & Services)](#level-3-component-diagram-angular-modules--services)
   - [Level 4: Code / Class Diagram (LLD)](#level-4-code--class-diagram-lld)
3. [Frontend Architectural Components: The 6 Core Parameters](#3-frontend-architectural-components-the-6-core-parameters)
   - [Component 1: CoreModule & HTTP Interceptor Pipeline](#component-1-coremodule--http-interceptor-pipeline)
   - [Component 2: LocationCascadeFeatureModule (Smart Container & Reactive Forms)](#component-2-locationcascadefeaturemodule-smart-container--reactive-forms)
   - [Component 3: LocationApiService & RxJS Stream Orchestrator](#component-3-locationapiservice--rxjs-stream-orchestrator)
   - [Component 4: SharedModule & Reusable Presentation UI Components](#component-4-sharedmodule--reusable-presentation-ui-components)
4. [End-to-End Frontend Workflow & Backend Integration](#4-end-to-end-frontend-workflow--backend-integration)
   - [Angular Bootstrapping & Module Initialization Lifecycle](#angular-bootstrapping--module-initialization-lifecycle)
   - [RxJS Cascading Stream Execution (`switchMap` & Race-Condition Prevention)](#rxjs-cascading-stream-execution-switchmap--race-condition-prevention)
   - [Backend Endpoint Consumption Matrix](#backend-endpoint-consumption-matrix)
5. [Frontend Design Patterns Implemented](#5-frontend-design-patterns-implemented)

---

## 1. Visual Blueprints & UI Cascade Screenshots

All architectural diagrams and UI execution flows are maintained in the root [`/images`](../images) directory and referenced via relative paths (`../images/...`) so they render natively inside the `frontend/` directory on GitHub.

### End-to-End System Architecture Context
![System Architecture Overview](../images/Page_1.jpg)

### Backend Microservices Interaction Blueprint
![Microservices Data Flow](../images/Page_2.jpg)

### Angular Module Lifecycle & UI Cascade Execution
![Angular UI Cascade & Workflow](../images/Page_3.jpg)

---

## 2. Frontend HLD & LLD: The C4 Model (Levels of Abstraction)

### Level 1: System Context Diagram
Shows how end users interact with the Angular SPA and how the browser communicates exclusively with the backend **API Gateway**.

```mermaid
C4Context
    title Level 1: System Context - Country-State Cascade Frontend

    Person(endUser, "End User / Administrator", "Interacts with hierarchical Country -> State -> City dropdowns and submits location forms.")
    System(angularSpa, "Country-State Cascade Frontend (Angular)", "Browser-based reactive SPA delivering instant cascading dropdowns and client-side caching.")
    System_Ext(apiGateway, "Spring Cloud API Gateway", "Single backend ingress point routing /api/v1/** REST calls to Spring Boot microservices.")

    Rel(endUser, angularSpa, "Selects locations & submits forms", "HTTPS / Browser DOM")
    Rel(angularSpa, apiGateway, "Sends asynchronous REST requests", "JSON / HTTPS")
```

### Level 2: Container Diagram (Browser Runtime)
Illustrates the runtime containers executing inside the client's web browser versus the edge backend gateway.

```mermaid
C4Container
    title Level 2: Container Diagram - Browser & Edge Runtime

    Person(user, "Web User", "Desktop / Mobile Browser")

    Container_Boundary(browserBoundary, "Client Browser Runtime") {
        Container(angularApp, "Angular SPA Bundle", "Angular 16+, TypeScript, RxJS", "Executes routing, reactive form state, and DOM rendering.")
        ContainerDb(sessionCache, "In-Memory Client Cache", "TypeScript Map / RxJS ReplaySubject", "Caches already-fetched country/state lists during the active browser session.")
    }

    Container_Ext(gateway, "API Gateway", "Spring Cloud Gateway", "Handles CORS, rate limiting, and routes to Location Microservice.")

    Rel(user, angularApp, "Interacts with UI controls", "DOM Events")
    Rel(angularApp, sessionCache, "Checks local cache before network call", "In-Memory Lookup")
    Rel(angularApp, gateway, "Fetches uncached location hierarchies", "REST / JSON (HTTPS)")
```

### Level 3: Component Diagram (Angular Modules & Services)
Breaks down the internal Angular module boundaries and service dependencies (aligning with [Page 3](../images/Page_3.jpg)).

```mermaid
C4Component
    title Level 3: Component Diagram - Angular Application Architecture

    Container_Ext(gateway, "API Gateway", "Spring Cloud Gateway")

    Container_Boundary(ngApp, "Angular Application") {
        Component(appModule, "AppModule / AppRoutingModule", "Root Module", "Bootstraps root component and configures lazy-loaded feature routes.")
        Component(coreModule, "CoreModule", "Singleton Services", "Hosts LocationApiService, ClientCacheInterceptor, and HttpErrorInterceptor.")
        Component(featureModule, "LocationCascadeFeatureModule", "Lazy Feature Module", "Hosts smart container component managing FormGroup and RxJS valueChanges streams.")
        Component(sharedModule, "SharedModule", "UI Component Library", "Provides dumb/presentational dropdown components, loaders, and validation pipes.")
    }

    Rel(appModule, coreModule, "Imports once at startup")
    Rel(appModule, featureModule, "Lazy-loads via Router")
    Rel(featureModule, sharedModule, "Imports reusable UI widgets")
    Rel(featureModule, coreModule, "Injects LocationApiService")
    Rel(coreModule, gateway, "Executes intercepted HTTP requests", "HttpClient / JSON")
```

### Level 4: Code / Class Diagram (LLD)
Represents the Low-Level Design (LLD) TypeScript interfaces, reactive form controllers, interceptors, and API service contracts.

```mermaid
classDiagram
    class CountryDTO {
        +number id
        +string isoCode
        +string name
        +string phoneCode
    }

    class StateDTO {
        +number id
        +string stateCode
        +string name
        +number countryId
    }

    class CityDTO {
        +number id
        +string name
        +number stateId
    }

    class LocationCascadeComponent {
        -FormGroup locationForm
        -CountryDTO[] countries
        -StateDTO[] states
        -CityDTO[] cities
        -boolean isLoadingStates
        -boolean isLoadingCities
        -Subject~void~ destroy$
        +ngOnInit() void
        -initCascadingListeners() void
        +onSubmit() void
        +ngOnDestroy() void
    }

    class LocationApiService {
        -HttpClient http
        -string baseUrl
        +getAllCountries() Observable~ApiResponse~CountryDTO[]~~
        +getStatesByCountry(countryId: number) Observable~ApiResponse~StateDTO[]~~
        +getCitiesByState(stateId: number) Observable~ApiResponse~CityDTO[]~~
    }

    class ClientCacheInterceptor {
        -Map~string, HttpResponse~ cache
        +intercept(req: HttpRequest, next: HttpHandler) Observable~HttpEvent~
    }

    LocationCascadeComponent --> LocationApiService : injects & subscribes
    LocationCascadeComponent --> CountryDTO : renders
    LocationCascadeComponent --> StateDTO : renders
    LocationCascadeComponent --> CityDTO : renders
    LocationApiService ..> ClientCacheInterceptor : intercepted by
```

---

## 3. Frontend Architectural Components: The 6 Core Parameters

### Component 1: `CoreModule` & HTTP Interceptor Pipeline

1. **Primary Purpose & Key Responsibilities**
   - Enforces singleton service instantiation across the entire Angular application using a constructor module-import guard (`@Optional() @SkipSelf()`).
   - Intercepts every outgoing `HttpRequest` and incoming `HttpResponse` via `ClientCacheInterceptor` (in-memory GET caching) and `HttpErrorInterceptor` (centralized error normalization and user toast notifications).
2. **Measuring Success (KPIs)**
   - **Duplicate Network Call Reduction:** $> 80\%$ reduction in redundant `GET` requests when a user toggles back and forth between previously selected countries.
   - **Interceptor Processing Overhead:** $< 1\text{ ms}$ per HTTP request.
   - **Unhandled Promise/Observable Rejection Rate:** $0\%$ (all HTTP $4\text{xx}/5\text{xx}$ errors caught and formatted gracefully).
3. **Data Flow, Response Times & Failure Impact**
   - **Data Flow:** `LocationApiService` $\rightarrow$ `ClientCacheInterceptor` $\rightarrow$ `[Cache Hit: return of(cachedResponse)]` / `[Cache Miss: forward to HttpErrorInterceptor -> API Gateway -> store in Map]`.
   - **Response Times:** $< 1\text{ ms}$ on browser cache hit; $15\text{–}60\text{ ms}$ on network cache miss.
   - **Failure Impact:** **High.** If an interceptor fails to rethrow errors properly (`throwError`), UI loading spinners could remain stuck indefinitely. Mitigated by `finalize(() => isLoading = false)` operators in components.
4. **Technologies, Advantages & Limitations**
   - **Technologies:** Angular `HttpClient`, `HttpInterceptor`, RxJS `of`, `tap`, `catchError`, `throwError`.
   - **Advantages:** Zero boilerplate caching and error handling inside feature components; keeps business components clean and declarative.
   - **Limitations:** In-memory `Map` cache clears on hard browser refresh (`F5`) and requires cache invalidation if an admin mutates master data in the same session.
5. **Scalability & Performance Targets**
   - **Memory Footprint Cap:** LRU/size-bounded cache cap (e.g., max $100$ cached URL entries) prevents browser tab memory bloat during extended sessions.
6. **Security, Reliability & Compliance**
   - **Security:** Automatically attaches `Authorization: Bearer <JWT>` headers for protected admin routes; sanitizes error payloads before displaying in DOM to prevent XSS.
   - **Reliability:** Implements exponential backoff retry (`retry({ count: 2, delay: 500 })`) on transient HTTP `503 Service Unavailable` responses.

---

### Component 2: `LocationCascadeFeatureModule` (Smart Container & Reactive Forms)

1. **Primary Purpose & Key Responsibilities**
   - Acts as the stateful **Smart Container** managing the `FormGroup` (`countryId`, `stateId`, `cityId`), dependent dropdown enable/disable states, loading indicators, and form submission payloads.
2. **Measuring Success (KPIs)**
   - **First Contentful Paint (FCP) of Location Form:** $< 1.2\text{ seconds}$ on 4G networks.
   - **UI Input-to-Dropdown Cascade Latency:** $< 50\text{ ms}$ perceived latency after country selection.
   - **Race-Condition Defect Rate:** $0\%$ (child dropdowns never display stale options from a previous parent selection).
3. **Data Flow, Response Times & Failure Impact**
   - **Data Flow:** `User Selection` $\rightarrow$ `FormControl.valueChanges` $\rightarrow$ `Reset Dependent Controls` $\rightarrow$ `LocationApiService` $\rightarrow$ `Update Component ViewModel`.
   - **Response Times:** Immediate synchronous control reset ($< 2\text{ ms}$), followed by asynchronous population ($1\text{–}50\text{ ms}$).
   - **Failure Impact:** **Moderate-to-High.** If the feature module fails to load (e.g., network drop during lazy chunk fetch), the user cannot complete location selection. Mitigated via router error handling and retry prompts.
4. **Technologies, Advantages & Limitations**
   - **Technologies:** Angular `ReactiveFormsModule`, RxJS (`switchMap`, `distinctUntilChanged`, `takeUntil`, `finalize`), `ChangeDetectionStrategy.OnPush`.
   - **Advantages:** `OnPush` change detection minimizes Angular dirty-checking cycles; `takeUntil(this.destroy$)` guarantees zero memory leaks upon route navigation.
   - **Limitations:** Requires disciplined reactive programming knowledge compared to simple template-driven `[(ngModel)]` bindings.
5. **Scalability & Performance Targets**
   - **Bundle Size Target:** Lazy-loaded feature chunk kept under $45\text{ KB}$ (gzipped) for instant route transitions.
   - **DOM Rendering Target:** Smooth rendering of $250+$ countries and $4,000+$ states without UI frame drops ($60\text{ FPS}$).
6. **Security, Reliability & Compliance**
   - **Security:** Enforces client-side schema validation (`Validators.required`, numeric ID checks) prior to dispatching `POST` payloads.
   - **Compliance:** Full **WCAG 2.1 AA** accessibility compliance using semantic `<label for="...">`, `aria-busy`, and keyboard-navigable dropdown attributes.

---

### Component 3: `LocationApiService` & RxJS Stream Orchestrator

1. **Primary Purpose & Key Responsibilities**
   - Encapsulates all backend REST API contracts, environment-aware base URLs (`environment.apiBaseUrl`), strict TypeScript generics (`ApiResponse<T>`), and response payload unwrapping (`map(res => res.data)`).
2. **Measuring Success (KPIs)**
   - **Type Safety Coverage:** $100\%$ strongly typed request/response DTO interfaces (zero `any` types).
   - **API Contract Drift Errors:** $0$ runtime property-access exceptions (`Cannot read properties of undefined`).
3. **Data Flow, Response Times & Failure Impact**
   - **Data Flow:** `Component` $\rightarrow$ `LocationApiService.getStatesByCountry(id)` $\rightarrow$ `HttpClient.get<ApiResponse<StateDTO[]>>()` $\rightarrow$ `RxJS map()` $\rightarrow$ `Observable<StateDTO[]>`.
   - **Failure Impact:** **High.** Acts as the sole data bridge to the backend; malformed URLs or missing path parameters immediately break dropdown population.
4. **Technologies, Advantages & Limitations**
   - **Technologies:** Angular `HttpClient`, TypeScript Generics, RxJS `Observable` & `map`.
   - **Advantages:** Decouples backend URI structures from UI components; changing `/api/v1` to `/api/v2` requires editing only one service file.
   - **Limitations:** Stateless by design; does not hold UI state directly (delegates state to components/interceptors).
5. **Scalability & Performance Targets**
   - **Concurrent Stream Cancellation:** $100\%$ cancellation of superseded XHR/Fetch requests via upstream `switchMap`.
6. **Security, Reliability & Compliance**
   - **Security:** Uses `encodeURIComponent()` on dynamic path/query parameters to prevent URL injection.

---

### Component 4: `SharedModule` & Reusable Presentation UI Components

1. **Primary Purpose & Key Responsibilities**
   - Provides stateless, reusable **Dumb/Presentational Components** (custom searchable select boxes, inline validation error banners, skeleton loaders) configured with `@Input()` and `@Output()`.
2. **Measuring Success (KPIs)**
   - **Component Reusability Rate:** Used across $100\%$ of forms within the application.
   - **Render Cycle Efficiency:** Zero unnecessary re-renders when parent state unrelated to `@Input()` changes.
3. **Data Flow, Response Times & Failure Impact**
   - **Data Flow:** `Smart Container (@Input items, @Input disabled)` $\rightarrow$ `Shared Dropdown UI` $\rightarrow$ `@Output selectionChange` $\rightarrow$ `Smart Container`.
   - **Failure Impact:** **Low-to-Moderate.** Visual rendering glitches affect UX but do not corrupt underlying form data models.
4. **Technologies, Advantages & Limitations**
   - **Technologies:** Angular Standalone/Shared Directives, `ControlValueAccessor` (CVA), CSS Grid/Flexbox.
   - **Advantages:** Implementing `ControlValueAccessor` allows custom dropdown widgets to plug natively into Angular Reactive Forms (`formControlName`).
   - **Limitations:** Implementing `ControlValueAccessor` adds initial boilerplate (`writeValue`, `registerOnChange`, `registerOnTouched`, `setDisabledState`).
5. **Scalability & Performance Targets**
   - **Rendering Latency:** $< 16\text{ ms}$ per interaction frame ($60\text{ FPS}$).
6. **Security, Reliability & Compliance**
   - **Security:** Relies on Angular's built-in `DomSanitizer` interpolation (`{{ item.name }}`) to automatically escape HTML entities.

---

## 4. End-to-End Frontend Workflow & Backend Integration

### Angular Bootstrapping & Module Initialization Lifecycle

1. **Application Startup (`main.ts` $\rightarrow$ `AppModule`):**
   - Angular compiles/executes the root module, initializes `BrowserAnimationsModule`, sets up `AppRoutingModule`, and loads singleton providers from `CoreModule`.
2. **Route Resolution & Lazy Loading:**
   - Navigating to the root path (`/`) lazy-loads `LocationCascadeFeatureModule`, minimizing initial JavaScript bundle download time.
3. **Form Initialization (`ngOnInit`):**
   - `LocationCascadeComponent` builds the reactive `FormGroup`:
     - `countryId`: enabled, `Validators.required`
     - `stateId`: `{ value: null, disabled: true }`, `Validators.required`
     - `cityId`: `{ value: null, disabled: true }`, `Validators.required`
   - Calls `LocationApiService.getAllCountries()` to populate the root Country dropdown immediately.

### RxJS Cascading Stream Execution (`switchMap` & Race-Condition Prevention)

When a user interacts with the cascading dropdowns, Angular executes a deterministic reactive pipeline:

```text
[Step 1: User Selects Country (e.g., ID = 101)]
       │
       ▼
[Step 2: countryId.valueChanges emits 101]
       │
       ├──► Synchronously resets & disables `stateId` and `cityId` controls
       ├──► Sets `isLoadingStates = true`
       ▼
[Step 3: distinctUntilChanged() -> switchMap(id => apiService.getStatesByCountry(id))]
       │
       ├──► If user rapidly picks Country ID = 102 before 101 finishes:
       │    switchMap IMMEDIATELY aborts the in-flight HTTP request for 101!
       ▼
[Step 4: ClientCacheInterceptor checks browser Map cache]
       │
       ├──► Cache HIT:  Returns Observable<StateDTO[]> in < 1ms
       └──► Cache MISS: Sends GET /api/v1/countries/101/states to API Gateway
       │
       ▼
[Step 5: Response arrives -> Enables `stateId` control -> Populates State options]
```

### Backend Endpoint Consumption Matrix

| Angular Caller (`LocationApiService`) | HTTP Method & Gateway URL | Trigger Scenario / Use Case | Expected Backend Response |
| :--- | :--- | :--- | :--- |
| `getAllCountries()` | `GET /api/v1/countries` | `LocationCascadeComponent.ngOnInit()` on page load | `200 OK` — `ApiResponse<CountryDTO[]>` |
| `getStatesByCountry(countryId)` | `GET /api/v1/countries/{countryId}/states` | `countryId.valueChanges` stream when user selects a country | `200 OK` — `ApiResponse<StateDTO[]>` |
| `getCitiesByState(stateId)` | `GET /api/v1/states/{stateId}/cities` | `stateId.valueChanges` stream when user selects a state | `200 OK` — `ApiResponse<CityDTO[]>` |
| `submitLocationSelection(dto)` | `POST /api/v1/locations/validate` | User clicks **Submit** after selecting Country, State, and City | `200 OK` / `201 Created` — Confirmation payload |
| `createState(countryId, dto)` | `POST /api/v1/countries/{countryId}/states` | Admin view adding a new state under an existing country | `201 Created` — Newly persisted `StateDTO` |

---

## 5. Frontend Design Patterns Implemented

1. **Smart / Dumb (Container / Presentational) Component Pattern:**
   - Separates stateful RxJS orchestration (`LocationCascadeComponent`) from pure UI rendering (`SharedModule` components).
2. **Facade / Service Layer Pattern (`LocationApiService`):**
   - Abstracts HTTP transport details, endpoint URIs, and DTO mapping behind clean Observable methods.
3. **Chain of Responsibility Pattern (`HttpInterceptor` Pipeline):**
   - Requests pass sequentially through `AuthInterceptor` $\rightarrow$ `ClientCacheInterceptor` $\rightarrow$ `HttpErrorInterceptor`.
4. **Observer & Reactive Stream Pattern (RxJS):**
   - Replaces imperative nested callbacks with composable declarative pipelines (`valueChanges`, `switchMap`, `tap`, `finalize`).
5. **Singleton Pattern (`CoreModule` Guard):**
   - Guarantees single instances of stateful services and caches across lazy-loaded module boundaries.
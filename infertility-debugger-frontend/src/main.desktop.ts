import { bootstrapApplication } from '@angular/platform-browser';
import { mergeApplicationConfig } from '@angular/core';

import { API_BASE_URL } from './app/api/assessment-api';
import { App } from './app/app';
import { appConfig } from './app/app.config';

/** Entry of the Windows desktop package (TASK-039): the page and the API share one private origin. */
const desktopConfig = mergeApplicationConfig(appConfig, {
  providers: [{ provide: API_BASE_URL, useValue: '' }],
});

bootstrapApplication(App, desktopConfig).catch((err) => console.error(err));

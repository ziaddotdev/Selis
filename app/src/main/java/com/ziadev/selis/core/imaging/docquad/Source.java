/*
 * Copyright 2026 Christian Kierdorf
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 */
package com.ziadev.selis.core.imaging.docquad;

/** Which detector produced a {@link DetectionResult}. */
public enum Source {
  /** Neural DocQuad-256 corner/mask model. */
  DOCQUAD,
  /** Classical edge/contour fallback. */
  CONTOUR
}

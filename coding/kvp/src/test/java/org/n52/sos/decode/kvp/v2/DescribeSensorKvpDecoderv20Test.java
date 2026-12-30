/*
 * Copyright (C) 2012-2023 52°North Spatial Information Research GmbH
 *
 * This program is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 as published
 * by the Free Software Foundation.
 *
 * If the program is linked with libraries which are licensed under one of
 * the following licenses, the combination of the program with the linked
 * library is not considered a "derivative work" of the program:
 *
 *     - Apache License, version 2.0
 *     - Apache Software License, version 1.0
 *     - GNU Lesser General Public License, version 3
 *     - Mozilla Public License, versions 1.0, 1.1 and 2.0
 *     - Common Development and Distribution License (CDDL), version 1.0
 *
 * Therefore the distribution of the program linked with libraries licensed
 * under the aforementioned licenses, is permitted by the copyright holders
 * if the distribution is compliant with both the GNU General Public
 * License version 2 and the aforementioned licenses.
 *
 * This program is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General
 * Public License for more details.
 */
package org.n52.sos.decode.kvp.v2;

import java.util.HashMap;
import java.util.Map;

import org.hamcrest.CoreMatchers;
import org.hamcrest.MatcherAssert;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.n52.shetland.ogc.gml.time.IndeterminateValue;
import org.n52.shetland.ogc.gml.time.Time;
import org.n52.shetland.ogc.gml.time.TimeInstant;
import org.n52.shetland.ogc.gml.time.TimePeriod;
import org.n52.shetland.ogc.ows.OWSConstants.RequestParams;
import org.n52.shetland.ogc.sos.Sos2Constants;
import org.n52.shetland.ogc.sos.SosConstants;
import org.n52.shetland.ogc.sos.request.DescribeSensorRequest;
import org.n52.svalbard.decode.exception.DecodingException;

public class DescribeSensorKvpDecoderv20Test {
    private static final String PROCEDURE = "testprocedure";

    private static final String PROCEDURE_DESCRIPTION_FORMAT = "http://www.opengis.net/sensorml/2.0";

    private static final DateTime START = new DateTime(2012, 1, 1, 0, 0, 0, DateTimeZone.UTC);

    private static final DateTime END = new DateTime(2012, 1, 2, 0, 0, 0, DateTimeZone.UTC);

    private DescribeSensorKvpDecoderv20 decoder;

    @Before
    public void setUp() {
        this.decoder = new DescribeSensorKvpDecoderv20();
    }

    @Test
    public void shouldDecodeRequestWithoutValidTime() throws DecodingException {
        DescribeSensorRequest request = decoder.decode(createMap());
        MatcherAssert.assertThat(request.getProcedure(), CoreMatchers.is(PROCEDURE));
        MatcherAssert.assertThat(request.getProcedureDescriptionFormat(),
                CoreMatchers.is(PROCEDURE_DESCRIPTION_FORMAT));
        MatcherAssert.assertThat(request.isSetValidTime(), CoreMatchers.is(false));
    }

    @Test
    public void shouldDecodeValidTimeInstant() throws DecodingException {
        Time validTime = decodeValidTime("2012-01-01T00:00:00Z");
        MatcherAssert.assertThat(validTime, CoreMatchers.instanceOf(TimeInstant.class));
        assertSameInstant(((TimeInstant) validTime).getValue(), START);
    }

    @Test
    public void shouldDecodeIndeterminateValidTime() throws DecodingException {
        Time validTime = decodeValidTime("latest");
        MatcherAssert.assertThat(validTime, CoreMatchers.instanceOf(TimeInstant.class));
        MatcherAssert.assertThat(((TimeInstant) validTime).getIndeterminateValue(),
                CoreMatchers.is(new IndeterminateValue("latest")));
    }

    @Test
    public void shouldDecodeValidTimePeriod() throws DecodingException {
        assertPeriod(decodeValidTime("2012-01-01T00:00:00.000Z/2012-01-02T00:00:00.000Z"));
    }

    @Test
    public void shouldDecodeValidTimePeriodWithDurationAsEnd() throws DecodingException {
        assertPeriod(decodeValidTime("2012-01-01T00:00:00.000Z/P1D"));
    }

    @Test
    public void shouldDecodeValidTimePeriodWithDurationAsStart() throws DecodingException {
        assertPeriod(decodeValidTime("P1D/2012-01-02T00:00:00.000Z"));
    }

    @Test
    public void shouldRejectValidTimeWithMoreThanTwoParts() {
        Assert.assertThrows(DecodingException.class,
                () -> decodeValidTime("2012-01-01/2012-01-02/2012-01-03"));
    }

    private Time decodeValidTime(String validTime) throws DecodingException {
        Map<String, String> map = createMap();
        map.put(Sos2Constants.DescribeSensorParams.validTime.name(), validTime);
        return decoder.decode(map).getValidTime();
    }

    private void assertPeriod(Time time) {
        MatcherAssert.assertThat(time, CoreMatchers.instanceOf(TimePeriod.class));
        assertSameInstant(((TimePeriod) time).getStart(), START);
        assertSameInstant(((TimePeriod) time).getEnd(), END);
    }

    private void assertSameInstant(DateTime actual, DateTime expected) {
        MatcherAssert.assertThat(actual.getMillis(), CoreMatchers.is(expected.getMillis()));
    }

    private Map<String, String> createMap() {
        Map<String, String> map = new HashMap<>();
        map.put(RequestParams.service.name(), SosConstants.SOS);
        map.put(RequestParams.request.name(), SosConstants.Operations.DescribeSensor.name());
        map.put(RequestParams.version.name(), Sos2Constants.SERVICEVERSION);
        map.put(SosConstants.DescribeSensorParams.procedure.name(), PROCEDURE);
        map.put(Sos2Constants.DescribeSensorParams.procedureDescriptionFormat.name(), PROCEDURE_DESCRIPTION_FORMAT);
        return map;
    }
}

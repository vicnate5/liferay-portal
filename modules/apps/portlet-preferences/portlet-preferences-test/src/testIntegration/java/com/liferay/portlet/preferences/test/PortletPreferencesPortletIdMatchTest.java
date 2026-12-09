/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portlet.preferences.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.layout.test.util.LayoutTestUtil;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.model.PortletPreferences;
import com.liferay.portal.kernel.service.PortletPreferencesLocalService;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.rule.DeleteAfterTestRun;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.PortletKeys;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import java.util.ArrayList;
import java.util.List;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Victor Ware
 */
@RunWith(Arquillian.class)
public class PortletPreferencesPortletIdMatchTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new LiferayIntegrationTestRule();

	@Before
	public void setUp() throws Exception {
		_group = GroupTestUtil.addGroup();

		_layout = LayoutTestUtil.addTypePortletLayout(_group);

		_portletId = StringBundler.concat(
			"com_liferay_test_", RandomTestUtil.randomString(), "_Portlet");

		_instancePortletId1 = _portletId + "_INSTANCE_" + _randomInstanceId();
		_instancePortletId2 = _portletId + "_INSTANCE_" + _randomInstanceId();

		_addPortletPreferences(_portletId);
		_addPortletPreferences(_instancePortletId1);
		_addPortletPreferences(_instancePortletId2);
	}

	@Test
	public void testGetPortletPreferencesByCompanyIdAndGroupIdWithBasePortletId() {
		List<String> portletIds = _getPortletIds(
			_portletPreferencesLocalService.getPortletPreferences(
				_layout.getCompanyId(), _layout.getGroupId(),
				PortletKeys.PREFS_OWNER_ID_DEFAULT,
				PortletKeys.PREFS_OWNER_TYPE_LAYOUT, _portletId, false));

		Assert.assertEquals(portletIds.toString(), 3, portletIds.size());
		Assert.assertTrue(portletIds.contains(_portletId));
		Assert.assertTrue(portletIds.contains(_instancePortletId1));
		Assert.assertTrue(portletIds.contains(_instancePortletId2));
	}

	@Test
	public void testGetPortletPreferencesByCompanyIdAndGroupIdWithInstancePortletId() {
		List<String> portletIds = _getPortletIds(
			_portletPreferencesLocalService.getPortletPreferences(
				_layout.getCompanyId(), _layout.getGroupId(),
				PortletKeys.PREFS_OWNER_ID_DEFAULT,
				PortletKeys.PREFS_OWNER_TYPE_LAYOUT, _instancePortletId1,
				false));

		Assert.assertEquals(portletIds.toString(), 1, portletIds.size());
		Assert.assertEquals(_instancePortletId1, portletIds.get(0));
	}

	@Test
	public void testGetPortletPreferencesByCompanyIdWithBasePortletId() {
		List<String> portletIds = _getPortletIds(
			_portletPreferencesLocalService.getPortletPreferences(
				_layout.getCompanyId(), PortletKeys.PREFS_OWNER_ID_DEFAULT,
				PortletKeys.PREFS_OWNER_TYPE_LAYOUT, _portletId));

		Assert.assertEquals(portletIds.toString(), 1, portletIds.size());
		Assert.assertEquals(_portletId, portletIds.get(0));
	}

	@Test
	public void testGetPortletPreferencesByCompanyIdWithInstancePortletId() {
		List<String> portletIds = _getPortletIds(
			_portletPreferencesLocalService.getPortletPreferences(
				_layout.getCompanyId(), PortletKeys.PREFS_OWNER_ID_DEFAULT,
				PortletKeys.PREFS_OWNER_TYPE_LAYOUT, _instancePortletId1));

		Assert.assertEquals(portletIds.toString(), 1, portletIds.size());
		Assert.assertEquals(_instancePortletId1, portletIds.get(0));
	}

	@Test
	public void testGetPortletPreferencesByCompanyIdWithUnderscoreLookalike() {
		String lookalikePortletId = _instancePortletId1.replace(
			"_INSTANCE_", "XINSTANCEX");

		_addPortletPreferences(lookalikePortletId);

		List<String> portletIds = _getPortletIds(
			_portletPreferencesLocalService.getPortletPreferences(
				_layout.getCompanyId(), PortletKeys.PREFS_OWNER_ID_DEFAULT,
				PortletKeys.PREFS_OWNER_TYPE_LAYOUT, _instancePortletId1));

		Assert.assertEquals(portletIds.toString(), 1, portletIds.size());
		Assert.assertEquals(_instancePortletId1, portletIds.get(0));
	}

	private void _addPortletPreferences(String portletId) {
		_portletPreferencesLocalService.addPortletPreferences(
			_layout.getCompanyId(), PortletKeys.PREFS_OWNER_ID_DEFAULT,
			PortletKeys.PREFS_OWNER_TYPE_LAYOUT, _layout.getPlid(), portletId,
			null, null);
	}

	private List<String> _getPortletIds(
		List<PortletPreferences> portletPreferencesList) {

		List<String> portletIds = new ArrayList<>();

		for (PortletPreferences portletPreferences : portletPreferencesList) {
			if (portletPreferences.getPlid() == _layout.getPlid()) {
				portletIds.add(portletPreferences.getPortletId());
			}
		}

		return portletIds;
	}

	private String _randomInstanceId() {
		return RandomTestUtil.randomString(4);
	}

	@DeleteAfterTestRun
	private Group _group;

	private String _instancePortletId1;
	private String _instancePortletId2;
	private Layout _layout;

	@Inject
	private PortletPreferencesLocalService _portletPreferencesLocalService;

	private String _portletId;

}
